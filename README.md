# EP\_SistemPreporukaNeo4j



\# EP Shop – Sistem preporuka proizvoda u Neo4j



Projekat iz predmeta Elektronsko poslovanje. Web shop (Spring Boot + Thymeleaf) u kojem je MySQL glavna baza,

a Neo4j graf služi za preporuke proizvoda na osnovu historije kupovina.



Autorice: Aida Begagić i Ajna Oparić



\## Tehnologije



\- Java 25, Spring Boot 4.1 (Web MVC, Data JPA, Security, Validation, Thymeleaf)

\- MySQL 8 (baza `shop\_db`), Neo4j 5 (Java driver)

\- Bootstrap 5.3, Bootstrap Icons i font Inter (učitavaju se s CDN-a, potreban je internet)



\## Pokretanje



1\. U MySQL-u pokrenuti skripte iz foldera `db/` ovim redom:

&#x20;  `setup.sql` → `schema.sql` → `migracija\_sigurnost.sql` → `seed.sql`

2\. Upaliti Neo4j 5 (npr. Neo4j Desktop) na `bolt://localhost:7687`.

3\. U `src/main/resources/application.properties` upisati svoje lozinke za MySQL i Neo4j.

4\. Pokrenuti `SistemPreporukeApplication` i otvoriti http://localhost:8080

5\. Prijaviti se kao admin i na početnoj stranici kliknuti Sinhronizuj Neo4j (graf se gradi iz MySQL-a).



Aplikacija radi i kad Neo4j nije upaljen, samo se tada ne prikazuju preporuke.



\## Demo nalozi



| Uloga | Email | Lozinka |

|---|---|---|

| Admin | admin@epshop.ba | admin1234 |

| Kupac | lejla.mujic@example.com (i ostali iz `seed.sql`) | lozinka123 |



\## Model grafa



```

(:Kupac)-\[:NARUCIO]->(:Narudzba {status})-\[:SADRZI {kolicina}]->(:Proizvod)-\[:U\_KATEGORIJI]->(:Kategorija)

```



`GrafSinhronizacija` upisuje promjene u graf nakon svakog commita u MySQL-u (događaji `ProizvodSacuvan`,

`ProizvodObrisan`, `NarudzbaSacuvana`), a admin dugme radi punu sinhronizaciju.



\## Vrste preporuka (`PreporukaService`)



| Preporuka | Gdje se vidi | Ideja |

|---|---|---|

| Kupci koji su kupili ovo, kupili su i | stranica proizvoda | ostali proizvodi kupaca koji su kupili ovaj proizvod |

| Slični proizvodi | stranica proizvoda | proizvodi s najviše zajedničkih kategorija |

| Preporučeno za vas | početna (prijavljeni kupac) | collaborative filtering: šta kupuju kupci sličnog ukusa, a vi još niste |



Otkazane narudžbe (`OTKAZANA`) se ne računaju. Graf vraća samo id-eve, a podaci za prikaz se čitaju iz MySQL-a.



REST: `GET /api/proizvodi/{id}/preporuke?tip=kupci|slicni\&limit=4`



Primjer upita ("kupci koji su kupili ovo"), može se pokrenuti u Neo4j Browseru:



```cypher

MATCH (p:Proizvod {id: 1})<-\[:SADRZI]-(n1:Narudzba)<-\[:NARUCIO]-(k:Kupac)

MATCH (k)-\[:NARUCIO]->(n2:Narudzba)-\[:SADRZI]->(drugi:Proizvod)

WHERE drugi <> p AND n1.status <> 'OTKAZANA' AND n2.status <> 'OTKAZANA'

RETURN drugi.naziv, count(DISTINCT k) AS kupaca

ORDER BY kupaca DESC

```



\## Dizajn



Sav zajednički izgled je u `templates/fragments/layout.html`: `<head>` sa stilom (boje, tipografija, dugmad, kartice),

navigacija, poruke, footer, kartica proizvoda, oznaka statusa narudžbe i sekcija s preporukama.

