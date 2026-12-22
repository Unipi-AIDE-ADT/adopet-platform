package org.unipi.adopet.repository.neo4j;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.neo4j.core.Neo4jClient;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional("neo4jTransactionManager")   // rolled back after each test
class Neo4jRepositoriesTest {

    @Autowired
    private Neo4jClient neo4j;
    @Autowired
    private AnimalNodeRepository animalNodeRepository;

    @Test
    void readsAnimalNodeWithTrait() {
        neo4j.query("""
                MERGE (t:Trait {name: 'CALM'})
                CREATE (:Animal {id: 'TEST-A1', name: 'Test', species: 'DOG', status: 'AVAILABLE'})-[:HAS_TRAIT]->(t)
                """).run();

        var animal = animalNodeRepository.findById("TEST-A1").orElseThrow();
        assertThat(animal.getStatus()).isEqualTo("AVAILABLE");
        assertThat(animal.getTraits()).extracting("name").containsExactly("CALM");
    }
}
