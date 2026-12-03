package ptf.si.ep.config;

import org.neo4j.driver.AuthTokens;
import org.neo4j.driver.Driver;
import org.neo4j.driver.GraphDatabase;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class Neo4jConfig {

    // Driver se ne spaja pri pokretanju (veza se otvara tek pri prvom upitu), pa aplikacija
    // radi i ako Neo4j nije upaljen. Driver je thread-safe i dovoljan je jedan za cijelu aplikaciju.
    @Bean(destroyMethod = "close")
    public Driver neo4jDriver(@Value("${graf.neo4j.uri}") String uri,
                              @Value("${graf.neo4j.username}") String korisnik,
                              @Value("${graf.neo4j.password}") String lozinka) {
        return GraphDatabase.driver(uri, AuthTokens.basic(korisnik, lozinka));
    }
}
