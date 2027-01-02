package org.unipi.adopet.sync;

import static org.assertj.core.api.Assertions.assertThat;
import static org.unipi.adopet.TestAnimals.animal;

import java.time.LocalDate;
import java.util.Set;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.neo4j.core.Neo4jClient;
import org.unipi.adopet.dto.response.ReconciliationReport;
import org.unipi.adopet.model.Animal;
import org.unipi.adopet.model.GraphOutboxEntry;
import org.unipi.adopet.model.enums.AnimalStatus;
import org.unipi.adopet.model.enums.Species;

@SpringBootTest
class ReconciliationTest {

    private static final String ID = "TEST-REC";

    @Autowired
    ReconciliationService reconciliationService;
    @Autowired
    MongoTemplate mongo;
    @Autowired
    Neo4jClient neo4j;

    @AfterEach
    void cleanUp() {
        mongo.remove(Query.query(Criteria.where("_id").is(ID)), Animal.class);
        mongo.remove(Query.query(Criteria.where("payload.animalId").is(ID)), GraphOutboxEntry.class);
        neo4j.query("MATCH (a:Animal {id: $id}) DETACH DELETE a").bind(ID).to("id").run();
    }

    @Test
    void reportsAndRepairsAnAnimalMissingFromTheGraph() {
        mongo.insert(animal(ID, Species.DOG, AnimalStatus.AVAILABLE, Set.of(), LocalDate.of(2022, 1, 1)));

        ReconciliationReport before = reconciliationService.check();
        assertThat(before.animals().missingInGraph()).contains(ID);
        assertThat(before.clean()).isFalse();

        ReconciliationReport after = reconciliationService.repair();
        assertThat(after.animals().missingInGraph()).doesNotContain(ID);
        Long nodes = neo4j.query("MATCH (a:Animal {id: $id}) RETURN count(a) AS n").bind(ID).to("id")
                .fetchAs(Long.class).one().orElse(0L);
        assertThat(nodes).isEqualTo(1L);
    }
}
