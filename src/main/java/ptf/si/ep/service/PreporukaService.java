package ptf.si.ep.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.neo4j.driver.Driver;
import org.neo4j.driver.Session;
import org.springframework.stereotype.Service;
import ptf.si.ep.dto.ProizvodDto;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class PreporukaService {


    private final Driver driver;
    private final ProizvodService proizvodService;

    public List<ProizvodDto> kupciKojiSuKupiliKupiliSu(Long proizvodId, int limit) {
        return preporuke("kupci su kupili", """
                MATCH (p:Proizvod {id: $id})<-[:SADRZI]-(n1:Narudzba)<-[:NARUCIO]-(k:Kupac)
                MATCH (k)-[:NARUCIO]->(n2:Narudzba)-[:SADRZI]->(drugi:Proizvod)
                WHERE drugi <> p AND n1.status <> 'OTKAZANA' AND n2.status <> 'OTKAZANA'
                RETURN drugi.id AS id, count(DISTINCT k) AS skor
                ORDER BY skor DESC, id
                LIMIT $limit
                """, Map.of("id", proizvodId, "limit", limit));
    }

    public List<ProizvodDto> slicniProizvodi(Long proizvodId, int limit) {
        return preporuke("slični proizvodi", """
                MATCH (p:Proizvod {id: $id})-[:U_KATEGORIJI]->(c:Kategorija)<-[:U_KATEGORIJI]-(drugi:Proizvod)
                WHERE drugi <> p
                RETURN drugi.id AS id, count(DISTINCT c) AS skor
                ORDER BY skor DESC, id
                LIMIT $limit
                """, Map.of("id", proizvodId, "limit", limit));
    }


    public List<ProizvodDto> zaKupca(Long kupacId, int limit) {
        List<ProizvodDto> preporuke = preporuke("za kupca", """
                MATCH (k:Kupac {id: $id})-[:NARUCIO]->(n:Narudzba)-[:SADRZI]->(p:Proizvod)
                WHERE n.status <> 'OTKAZANA'
                WITH k, collect(DISTINCT p) AS kupljeni
                UNWIND kupljeni AS p
                MATCH (p)<-[:SADRZI]-(n2:Narudzba)<-[:NARUCIO]-(drugi:Kupac)
                MATCH (drugi)-[:NARUCIO]->(n3:Narudzba)-[:SADRZI]->(prep:Proizvod)
                WHERE drugi <> k AND n2.status <> 'OTKAZANA' AND n3.status <> 'OTKAZANA' AND NOT prep IN kupljeni
                RETURN prep.id AS id, count(DISTINCT drugi) AS skor
                ORDER BY skor DESC, id
                LIMIT $limit
                """, Map.of("id", kupacId, "limit", limit));
        if (!preporuke.isEmpty()) {
            return preporuke;
        }
        return preporuke("za kupca po kategorijama", """
                MATCH (k:Kupac {id: $id})-[:NARUCIO]->(n:Narudzba)-[:SADRZI]->(p:Proizvod)
                WHERE n.status <> 'OTKAZANA'
                WITH collect(DISTINCT p) AS kupljeni
                UNWIND kupljeni AS p
                MATCH (p)-[:U_KATEGORIJI]->(c:Kategorija)<-[:U_KATEGORIJI]-(prep:Proizvod)
                WHERE NOT prep IN kupljeni
                RETURN prep.id AS id, count(c) AS skor
                ORDER BY skor DESC, id
                LIMIT $limit
                """, Map.of("id", kupacId, "limit", limit));
    }

    private List<ProizvodDto> preporuke(String opis, String cypher, Map<String, Object> parametri) {
        List<Long> ids;
        try (Session session = driver.session()) {
            ids = session.run(cypher, parametri).list(r -> r.get("id").asLong());
        } catch (RuntimeException e) {
            log.warn("Preporuke ({}) nisu dostupne: {}", opis, e.getMessage());
            return List.of();
        }
        if (ids.isEmpty()) {
            return List.of();
        }
        Map<Long, ProizvodDto> poId = proizvodService.findAllById(ids).stream()
                .collect(Collectors.toMap(ProizvodDto::id, Function.identity()));
        return ids.stream().map(poId::get).filter(p -> p != null).toList();
    }
}
