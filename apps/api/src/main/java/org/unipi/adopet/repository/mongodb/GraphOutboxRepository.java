package org.unipi.adopet.repository.mongodb;

import java.time.Instant;
import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.data.mongodb.repository.Update;
import org.unipi.adopet.model.GraphOutboxEntry;
import org.unipi.adopet.model.enums.OutboxStatus;

public interface GraphOutboxRepository extends MongoRepository<GraphOutboxEntry, String> {

    /** The oldest entries first. */
    List<GraphOutboxEntry> findTop200ByStatusAndCreatedAtBeforeOrderByCreatedAt(OutboxStatus status, Instant createdBefore);

    @Query("{ '_id': ?0 }")
    @Update("{ '$set': { 'status': 'DONE', 'processedAt': ?1 } }")
    void markDone(String id, Instant processedAt);

    @Query("{ '_id': ?0 }")
    @Update("{ '$set': { 'status': ?1, 'attempts': ?2, 'lastError': ?3 } }")
    void recordFailure(String id, OutboxStatus next, int attempts, String error);
}
