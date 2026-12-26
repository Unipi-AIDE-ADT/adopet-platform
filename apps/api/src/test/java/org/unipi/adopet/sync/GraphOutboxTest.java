package org.unipi.adopet.sync;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.neo4j.core.Neo4jClient;
import org.unipi.adopet.model.GraphOutboxEntry;
import org.unipi.adopet.model.enums.OutboxStatus;

@SpringBootTest
class GraphOutboxTest {

    private static final String ADOPTER_ID = "test-outbox-adopter";

    @Autowired
    private GraphOutboxWriter writer;
    @Autowired
    private MongoTemplate mongo;
    @Autowired
    private Neo4jClient neo4j;

    @AfterEach
    void cleanUp() {
        neo4j.query("MATCH (u:Adopter {id: $id}) DETACH DELETE u").bind(ADOPTER_ID).to("id").run();
        mongo.remove(Query.query(Criteria.where("payload.adopterId").is(ADOPTER_ID)), GraphOutboxEntry.class);
    }

    @Test
    void entryIsAppliedAndMarkedDone() {
        writer.adopterUpserted(ADOPTER_ID, "Outbox Test");      // no transaction: applied at once

        GraphOutboxEntry entry = mongo.findOne(
                Query.query(Criteria.where("payload.adopterId").is(ADOPTER_ID)), GraphOutboxEntry.class);
        assertThat(entry.getStatus()).isEqualTo(OutboxStatus.DONE);
        assertThat(entry.getProcessedAt()).isNotNull();

        Long nodes = neo4j.query("MATCH (u:Adopter {id: $id}) RETURN count(u) AS n")
                .bind(ADOPTER_ID).to("id").fetchAs(Long.class).one().orElse(0L);
        assertThat(nodes).isEqualTo(1L);
    }

    @Test
    void applyingTwiceKeepsOneNode() {
        writer.adopterUpserted(ADOPTER_ID, "Outbox Test");
        writer.adopterUpserted(ADOPTER_ID, "Outbox Test");

        Long nodes = neo4j.query("MATCH (u:Adopter {id: $id}) RETURN count(u) AS n")
                .bind(ADOPTER_ID).to("id").fetchAs(Long.class).one().orElse(0L);
        assertThat(nodes).isEqualTo(1L);
    }
}
