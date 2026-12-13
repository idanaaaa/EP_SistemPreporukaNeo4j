package ptf.si.ep.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.neo4j.driver.Driver;
import org.neo4j.driver.Session;
import org.springframework.stereotype.Service;
import ptf.si.ep.dto.ProizvodDto;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class PreporukaService {

    private static final String BEZ_OTKAZANIH = "<> 'OTKAZANA'";

    private final Driver driver;
    private final ProizvodService proizvodService;

    public List<ProizvodDto> kupciKojiSuKupiliKupiliSu(Long proizvodId, int limit) {
        return ucitaj(upit("""
                MATCH (p:Proizvod {id: $id})<-[:SADRZI]-(n1:Narudzba)<-[:NARUCIO]-(k:Kupac)
                WHERE n1.status %s
                MATCH (k)-[:NARUCIO]->(n2:Narudzba)-[:SADRZI]->(d:Proizvod)
                WHERE n2.status %s AND d <> p
                RETURN d.id AS id, count(DISTINCT k) AS rezultat
                ORDER BY rezultat DESC, id
                LIMIT $limit
                """, Map.of("id", proizvodId, "limit", limit)), limit);
    }

    public List<ProizvodDto> slicniProizvodi(Long proizvodId, int limit) {
        return ucitaj(upit("""
                MATCH (p:Proizvod {id: $id})-[:U_KATEGORIJI]->(c:Kategorija)<-[:U_KATEGORIJI]-(d:Proizvod)
                WHERE d <> p
                RETURN d.id AS id, count(c) AS rezultat
                ORDER BY rezultat DESC, id
                LIMIT $limit
                """, Map.of("id", proizvodId, "limit", limit)), limit);
    }


    public List<ProizvodDto> zaKupca(Long kupacId, int limit) {
        Set<Long> ids = new LinkedHashSet<>();
        Map<String, Object> param = Map.of("id", kupacId, "limit", limit);

        ids.addAll(upit("""
                MATCH (k:Kupac {id: $id})-[:NARUCIO]->(n1:Narudzba)-[:SADRZI]->(z:Proizvod)
                      <-[:SADRZI]-(n2:Narudzba)<-[:NARUCIO]-(drugi:Kupac)
                WHERE n1.status %s AND n2.status %s AND drugi <> k
                WITH k, drugi, count(DISTINCT z) AS slicnost
                MATCH (drugi)-[:NARUCIO]->(n3:Narudzba)-[:SADRZI]->(p:Proizvod)
                WHERE n3.status %s
                  AND NOT EXISTS { MATCH (k)-[:NARUCIO]->(nk:Narudzba)-[:SADRZI]->(p) WHERE nk.status %s }
                WITH DISTINCT drugi, slicnost, p
                RETURN p.id AS id, sum(slicnost) AS rezultat
                ORDER BY rezultat DESC, id
                LIMIT $limit
                """, param));

        if (ids.size() < limit) {
            ids.addAll(upit("""
                    MATCH (k:Kupac {id: $id})-[:NARUCIO]->(n:Narudzba)-[:SADRZI]->(:Proizvod)
                          -[:U_KATEGORIJI]->(c:Kategorija)<-[:U_KATEGORIJI]-(p:Proizvod)
                    WHERE n.status %s
                      AND NOT EXISTS { MATCH (k)-[:NARUCIO]->(nk:Narudzba)-[:SADRZI]->(p) WHERE nk.status %s }
                    RETURN p.id AS id, count(DISTINCT c) AS rezultat
                    ORDER BY rezultat DESC, id
                    LIMIT $limit
                    """, param));
        }

        List<ProizvodDto> rezultat = new ArrayList<>(ucitaj(new ArrayList<>(ids), limit));
        if (rezultat.size() < limit) {
            Set<Long> vecTu = rezultat.stream().map(ProizvodDto::id).collect(Collectors.toSet());
            proizvodService.findNajprodavanije(limit).stream()
                    .filter(p -> !vecTu.contains(p.id()) && p.naStanju() > 0)
                    .limit(limit - rezultat.size())
                    .forEach(rezultat::add);
        }
        return rezultat;
    }

    private List<ProizvodDto> ucitaj(List<Long> ids, int limit) {
        if (ids.isEmpty()) {
            return List.of();
        }
        Map<Long, ProizvodDto> poId = proizvodService.findAllById(ids).stream()
                .collect(Collectors.toMap(ProizvodDto::id, Function.identity()));
        return ids.stream()
                .map(poId::get)
                .filter(p -> p != null && p.naStanju() > 0)
                .limit(limit)
                .toList();
    }

    private List<Long> upit(String cypher, Map<String, Object> parametri) {
        String pun = cypher.replace("%s", BEZ_OTKAZANIH);
        try (Session session = driver.session()) {
            return session.executeRead(tx -> tx.run(pun, parametri).list(r -> r.get("id").asLong()));
        } catch (RuntimeException e) {
            log.warn("Neo4j upit nije uspio, preporuke se preskaču: {}", e.getMessage());
            return List.of();
        }
    }
}