package org.unipi.adopet.sync;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.unipi.adopet.model.Animal;
import org.unipi.adopet.model.GraphOutboxEntry;
import org.unipi.adopet.model.enums.AnimalStatus;
import org.unipi.adopet.model.enums.GraphOutboxType;
import org.unipi.adopet.model.enums.OutboxStatus;
import org.unipi.adopet.model.enums.Trait;
import org.unipi.adopet.repository.mongodb.GraphOutboxRepository;
import org.unipi.adopet.util.AfterCommit;

/** The only way services change Neo4j. Call it inside the service's @Transactional method. */
@Component
@RequiredArgsConstructor
public class GraphOutboxWriter {

    private final GraphOutboxRepository graphOutboxRepository;
    private final GraphOutboxProcessor processor;

    public void adopterUpserted(String adopterId, String name) {
        queue(GraphOutboxType.ADOPTER_UPSERTED, Map.of("adopterId", adopterId, "name", name));
    }

    public void adopterDeleted(String adopterId) {
        queue(GraphOutboxType.ADOPTER_DELETED, Map.of("adopterId", adopterId));
    }

    public void preferencesReplaced(String adopterId, Collection<Trait> traits) {
        queue(GraphOutboxType.PREFERENCES_REPLACED,
                Map.of("adopterId", adopterId, "traits", traits.stream().map(Enum::name).toList()));
    }

    public void favoriteAdded(String adopterId, String animalId) {
        queue(GraphOutboxType.FAVORITE_ADDED, Map.of("adopterId", adopterId, "animalId", animalId));
    }

    public void favoriteRemoved(String adopterId, String animalId) {
        queue(GraphOutboxType.FAVORITE_REMOVED, Map.of("adopterId", adopterId, "animalId", animalId));
    }

    public void animalUpserted(Animal animal) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("animalId", animal.getId());
        payload.put("name", animal.getName());
        payload.put("species", animal.getSpecies().name());
        payload.put("status", animal.getStatus().name());
        payload.put("breed", animal.getBreed());
        payload.put("traits", animal.getTraits().stream().map(Enum::name).toList());
        queue(GraphOutboxType.ANIMAL_UPSERTED, payload);
    }

    public void animalStatusChanged(String animalId, AnimalStatus status) {
        queue(GraphOutboxType.ANIMAL_STATUS_CHANGED, Map.of("animalId", animalId, "status", status.name()));
    }

    public void adoption(String adopterId, String animalId, LocalDate date) {
        queue(GraphOutboxType.ADOPTION, Map.of("adopterId", adopterId, "animalId", animalId, "date", date.toString()));
    }

    private void queue(GraphOutboxType type, Map<String, Object> payload) {
        GraphOutboxEntry saved = graphOutboxRepository.insert(GraphOutboxEntry.builder()
                .type(type)
                .payload(payload)
                .status(OutboxStatus.PENDING)
                .createdAt(Instant.now())
                .build());
        AfterCommit.run(() -> processor.tryProcess(saved.getId()));
    }
}
