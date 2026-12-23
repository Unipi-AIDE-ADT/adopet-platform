package org.unipi.adopet.repository.neo4j;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.neo4j.core.Neo4jClient;
import org.springframework.transaction.annotation.Transactional;
import org.unipi.adopet.dto.response.RecommendationResponse;

@SpringBootTest
@Transactional("neo4jTransactionManager")
class GraphQueriesTest {

    private static final String EXAMPLE = """
            MERGE (calm:Trait {name: 'CALM'})
            MERGE (apt:Trait {name: 'APARTMENT_FRIENDLY'})
            MERGE (kids:Trait {name: 'GOOD_WITH_CHILDREN'})
            MERGE (chi:Breed {name: 'Chihuahua', species: 'DOG'})
            MERGE (lab:Breed {name: 'Labrador Retriever', species: 'DOG'})
            MERGE (bella:Animal {id: 'A1'}) SET bella.name = 'Bella', bella.species = 'DOG', bella.status = 'AVAILABLE'
            MERGE (luna:Animal {id: 'A2'}) SET luna.name = 'Luna', luna.species = 'DOG', luna.status = 'AVAILABLE'
            MERGE (rex:Animal {id: 'A3'}) SET rex.name = 'Rex', rex.species = 'DOG', rex.status = 'AVAILABLE'
            MERGE (milo:Animal {id: 'A4'}) SET milo.name = 'Milo', milo.species = 'DOG', milo.status = 'ADOPTED'
            MERGE (bella)-[:HAS_TRAIT]->(calm) MERGE (bella)-[:HAS_TRAIT]->(apt) MERGE (bella)-[:OF_BREED]->(chi)
            MERGE (luna)-[:HAS_TRAIT]->(apt) MERGE (luna)-[:OF_BREED]->(chi)
            MERGE (rex)-[:HAS_TRAIT]->(kids) MERGE (rex)-[:OF_BREED]->(lab)
            MERGE (milo)-[:HAS_TRAIT]->(kids) MERGE (milo)-[:OF_BREED]->(lab)
            MERGE (marco:Adopter {id: 'u1'}) SET marco.name = 'Marco'
            MERGE (giulia:Adopter {id: 'u2'}) SET giulia.name = 'Giulia'
            MERGE (anna:Adopter {id: 'u3'}) SET anna.name = 'Anna'
            MERGE (marco)-[:FAVORITED]->(bella) MERGE (marco)-[:PREFERS]->(calm)
            MERGE (giulia)-[:FAVORITED]->(bella) MERGE (giulia)-[:FAVORITED]->(rex) MERGE (giulia)-[:PREFERS]->(calm)
            MERGE (anna)-[:PREFERS]->(calm) MERGE (anna)-[ad:ADOPTED]->(milo) SET ad.date = date() - duration({months: 6})
            """;

    @Autowired
    private Neo4jClient neo4j;
    @Autowired
    private AnimalNodeRepository repository;

    @BeforeEach
    void loadExample() {
        neo4j.query(EXAMPLE).run();
    }

    @Test
    void alsoLikedFindsWhatPeersSaved() {
        assertThat(repository.alsoLiked("u1", 10))
                .extracting(RecommendationResponse::animalId, RecommendationResponse::score)
                .containsExactly(org.assertj.core.groups.Tuple.tuple("A3", 1L));
    }

    @Test
    void similarScoresSharedTraitsAndBreed() {
        assertThat(repository.similar("A1", 1000))
                .anySatisfy(r -> {
                    assertThat(r.animalId()).isEqualTo("A2");
                    assertThat(r.score()).isEqualTo(2L);
                });
    }

    @Test
    void forYouSkipsSavedAnimals() {
        List<RecommendationResponse> forYou = repository.forYou("u1", 100_000);
        assertThat(forYou).extracting(RecommendationResponse::animalId).contains("A2").doesNotContain("A1");
    }

    @Test
    void adoptersLikeYouReturnsBreedAndTrait() {
        assertThat(repository.adoptersLikeYouAdopted("u1", 1000))
                .extracting("kind", "name")
                .contains(org.assertj.core.groups.Tuple.tuple("BREED", "Labrador Retriever"),
                        org.assertj.core.groups.Tuple.tuple("TRAIT", "GOOD_WITH_CHILDREN"));
    }

    @Test
    void adoptersLikeYouIgnoresOldAdoptions() {
        neo4j.query("""
                MATCH (anna:Adopter {id: 'u3'})
                MERGE (old:Animal {id: 'A5'})
                MERGE (breed:Breed {name: 'Test Old Breed', species: 'DOG'})
                MERGE (old)-[:OF_BREED]->(breed)
                MERGE (anna)-[ad:ADOPTED]->(old) SET ad.date = date() - duration({years: 3})
                """).run();

        assertThat(repository.adoptersLikeYouAdopted("u1", 1000))
                .extracting("name")
                .contains("Labrador Retriever")
                .doesNotContain("Test Old Breed");
    }

    @Test
    void overlookedOrdersByFewestSaves() {
        assertThat(repository.overlooked(List.of("A1", "A2", "A3"), 10))
                .extracting(RecommendationResponse::animalId, RecommendationResponse::score)
                .containsExactly(
                        org.assertj.core.groups.Tuple.tuple("A2", 0L),
                        org.assertj.core.groups.Tuple.tuple("A3", 1L),
                        org.assertj.core.groups.Tuple.tuple("A1", 2L));
    }
}
