package org.unipi.adopet.sync;

import java.time.Instant;
import java.util.Map;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.neo4j.core.Neo4jClient;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.unipi.adopet.model.GraphOutboxEntry;
import org.unipi.adopet.model.enums.OutboxStatus;
import org.unipi.adopet.repository.mongodb.GraphOutboxRepository;

/** Applies graph_outbox entries to Neo4j. Every statement is safe to run more than once. */
@Slf4j
@Component
@RequiredArgsConstructor
public class GraphOutboxProcessor {

    private static final int MAX_ATTEMPTS = 10;

    private final GraphOutboxRepository graphOutboxRepository;
    private final Neo4jClient neo4j;

    /** Called right after commit, and by the retry job. Never throws. */
    public void tryProcess(String entryId) {
        GraphOutboxEntry entry = graphOutboxRepository.findById(entryId).orElse(null);
        if (entry == null || entry.getStatus() != OutboxStatus.PENDING) {
            return;
        }
        try {
            apply(entry);
            graphOutboxRepository.markDone(entryId, Instant.now());
        } catch (RuntimeException e) {
            int attempts = entry.getAttempts() + 1;
            OutboxStatus next = attempts >= MAX_ATTEMPTS ? OutboxStatus.FAILED : OutboxStatus.PENDING;
            graphOutboxRepository.recordFailure(entryId, next, attempts, String.valueOf(e.getMessage()));
            log.warn("Graph sync failed for {} ({}), attempt {}: {}", entryId, entry.getType(), attempts, e.getMessage());
        }
    }

    /** Picks up whatever the "try now" missed: Neo4j was down, or the API stopped after a commit. */
    @Scheduled(fixedDelayString = "${adopet.graph-sync.interval-ms}")
    public void retryPending() {
        graphOutboxRepository.findTop200ByStatusAndCreatedAtBeforeOrderByCreatedAt(
                        OutboxStatus.PENDING, Instant.now().minusSeconds(2))
                .forEach(entry -> tryProcess(entry.getId()));
    }

    private void apply(GraphOutboxEntry entry) {
        Map<String, Object> p = entry.getPayload();
        switch (entry.getType()) {
            case ADOPTER_UPSERTED -> run("MERGE (u:Adopter {id: $adopterId}) SET u.name = $name", p);
            case ADOPTER_DELETED -> run("MATCH (u:Adopter {id: $adopterId}) DETACH DELETE u", p);
            case PREFERENCES_REPLACED -> run("""
                    MERGE (u:Adopter {id: $adopterId})
                    WITH u
                    OPTIONAL MATCH (u)-[old:PREFERS]->(:Trait)
                    DELETE old
                    WITH DISTINCT u
                    UNWIND $traits AS traitName
                    MATCH (t:Trait {name: traitName})
                    MERGE (u)-[:PREFERS]->(t)
                    """, p);
            case FAVORITE_ADDED -> run("""
                    MERGE (u:Adopter {id: $adopterId})
                    MERGE (a:Animal {id: $animalId})
                    MERGE (u)-[:FAVORITED]->(a)
                    """, p);
            case FAVORITE_REMOVED -> run("""
                    MATCH (:Adopter {id: $adopterId})-[f:FAVORITED]->(:Animal {id: $animalId})
                    DELETE f
                    """, p);
            case ANIMAL_UPSERTED -> run("""
                    MERGE (a:Animal {id: $animalId})
                    SET a.name = $name, a.species = $species, a.status = $status
                    WITH a
                    OPTIONAL MATCH (a)-[old:HAS_TRAIT|OF_BREED]->()
                    DELETE old
                    WITH DISTINCT a
                    OPTIONAL MATCH (b:Breed {name: $breed, species: $species})
                    FOREACH (_ IN CASE WHEN b IS NULL THEN [] ELSE [1] END | MERGE (a)-[:OF_BREED]->(b))
                    WITH a
                    UNWIND $traits AS traitName
                    MATCH (t:Trait {name: traitName})
                    MERGE (a)-[:HAS_TRAIT]->(t)
                    """, p);
            case ANIMAL_STATUS_CHANGED -> run("MATCH (a:Animal {id: $animalId}) SET a.status = $status", p);
            case ADOPTION -> run("""
                    MERGE (u:Adopter {id: $adopterId})
                    MERGE (a:Animal {id: $animalId})
                    MERGE (u)-[r:ADOPTED]->(a)
                    ON CREATE SET r.date = date($date)
                    SET a.status = 'ADOPTED'
                    """, p);
        }
    }

    private void run(String cypher, Map<String, Object> params) {
        neo4j.query(cypher).bindAll(params).run();
    }
}
