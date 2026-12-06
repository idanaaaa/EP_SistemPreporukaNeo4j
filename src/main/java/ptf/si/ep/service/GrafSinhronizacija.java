package ptf.si.ep.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.neo4j.driver.Driver;
import org.neo4j.driver.Session;
import org.neo4j.driver.TransactionContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionalEventListener;
import ptf.si.ep.dto.KategorijaDto;
import ptf.si.ep.dto.NarudzbaDto;
import ptf.si.ep.dto.ProizvodDto;
import ptf.si.ep.event.NarudzbaSacuvana;
import ptf.si.ep.event.ProizvodObrisan;
import ptf.si.ep.event.ProizvodSacuvan;
import ptf.si.ep.repository.NarudzbaRepository;
import ptf.si.ep.repository.ProizvodRepository;

import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class GrafSinhronizacija {

    private final Driver driver;
    private final ProizvodRepository proizvodRepository;
    private final NarudzbaRepository narudzbaRepository;

    // ---- Inkrementalno: događaji nakon commita u MySQL-u. Pad Neo4j-a ne smije srušiti kupovinu ----

    @TransactionalEventListener
    public void naProizvodSacuvan(ProizvodSacuvan event) {
        pokusaj("proizvod " + event.proizvod().id(), () -> upisi(tx -> upisiProizvod(tx, event.proizvod())));
    }

    @TransactionalEventListener
    public void naProizvodObrisan(ProizvodObrisan event) {
        pokusaj("brisanje proizvoda " + event.proizvodId(), () -> upisi(tx ->
                tx.run("MATCH (p:Proizvod {id: $id}) DETACH DELETE p", Map.of("id", event.proizvodId()))));
    }

    @TransactionalEventListener
    public void naNarudzbaSacuvana(NarudzbaSacuvana event) {
        pokusaj("narudžba " + event.narudzba().id(), () -> upisi(tx -> upisiNarudzbu(tx, event.narudzba())));
    }

    // ---- Potpuna sinhronizacija (admin dugme): graf se briše i gradi ponovo iz MySQL-a ----

    /**
     * @return broj proizvoda i narudžbi prenesenih u graf
     */
    @Transactional(readOnly = true)
    public int[] sinhronizujSve() {
        List<ProizvodDto> proizvodi = proizvodRepository.findAll().stream().map(ProizvodDto::from).toList();
        List<NarudzbaDto> narudzbe = narudzbaRepository.findAll().stream().map(NarudzbaDto::from).toList();
        // Neo4j ne dozvoljava izmjenu sheme (CONSTRAINT) u istoj transakciji u kojoj je već bilo upisa,
        // pa se ograničenja prprave zasebno, prije upisa podataka
        try (Session session = driver.session()) {
            session.run("CREATE CONSTRAINT kupac_id IF NOT EXISTS FOR (k:Kupac) REQUIRE k.id IS UNIQUE").consume();
            session.run("CREATE CONSTRAINT narudzba_id IF NOT EXISTS FOR (n:Narudzba) REQUIRE n.id IS UNIQUE").consume();
            session.run("CREATE CONSTRAINT proizvod_id IF NOT EXISTS FOR (p:Proizvod) REQUIRE p.id IS UNIQUE").consume();
            session.run("CREATE CONSTRAINT kategorija_id IF NOT EXISTS FOR (c:Kategorija) REQUIRE c.id IS UNIQUE").consume();
        }
        upisi(tx -> {
            // Graf je namijenjen samo ovoj aplikaciji, zato se briše sve
            tx.run("MATCH (n) DETACH DELETE n");
            proizvodi.forEach(p -> upisiProizvod(tx, p));
            narudzbe.forEach(n -> upisiNarudzbu(tx, n));
        });
        return new int[]{proizvodi.size(), narudzbe.size()};
    }

    // ---- Cypher ----

    private void upisiProizvod(TransactionContext tx, ProizvodDto p) {
        tx.run("""
                MERGE (p:Proizvod {id: $id})
                SET p.naziv = $naziv, p.cijena = $cijena
                """, Map.of("id", p.id(), "naziv", p.naziv(), "cijena", p.cijena().doubleValue()));
        // Veze prema kategorijama se brišu i prave ponovo, jer se kategorije proizvoda mogu mijenjati
        tx.run("MATCH (:Proizvod {id: $id})-[r:U_KATEGORIJI]->() DELETE r", Map.of("id", p.id()));
        for (KategorijaDto k : p.kategorije()) {
            tx.run("""
                    MATCH (p:Proizvod {id: $pid})
                    MERGE (c:Kategorija {id: $kid})
                    SET c.naziv = $knaziv
                    MERGE (p)-[:U_KATEGORIJI]->(c)
                    """, Map.of("pid", p.id(), "kid", k.id(), "knaziv", k.naziv()));
        }
    }

    private void upisiNarudzbu(TransactionContext tx, NarudzbaDto n) {
        tx.run("""
                MERGE (k:Kupac {id: $kupacId})
                SET k.ime = $kupacIme
                MERGE (n:Narudzba {id: $id})
                SET n.status = $status
                MERGE (k)-[:NARUCIO]->(n)
                """, Map.of("kupacId", n.kupacId(), "kupacIme", n.kupacIme(), "id", n.id(), "status", n.status()));
        n.stavke().forEach(s -> tx.run("""
                MATCH (n:Narudzba {id: $nid})
                MERGE (p:Proizvod {id: $pid})
                ON CREATE SET p.naziv = $naziv
                MERGE (n)-[r:SADRZI]->(p)
                SET r.kolicina = $kolicina
                """, Map.of("nid", n.id(), "pid", s.proizvodId(), "naziv", s.proizvodNaziv(),
                "kolicina", s.kolicina())));
    }

    private void upisi(java.util.function.Consumer<TransactionContext> posao) {
        try (Session session = driver.session()) {
            session.executeWriteWithoutResult(posao);
        }
    }

    private void pokusaj(String opis, Runnable posao) {
        try {
            posao.run();
        } catch (RuntimeException e) {
            log.warn("Neo4j nije ažuriran ({}): {}. Pokreni punu sinhronizaciju kad Neo4j proradi.", opis, e.getMessage());
        }
    }
}