package org.unipi.adopet.sync;

import java.time.Instant;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.neo4j.core.Neo4jClient;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.unipi.adopet.dto.response.ReconciliationReport;
import org.unipi.adopet.model.Shelter;
import org.unipi.adopet.model.User;
import org.unipi.adopet.model.enums.OutboxStatus;
import org.unipi.adopet.repository.mongodb.AnimalRepository;
import org.unipi.adopet.repository.mongodb.GraphOutboxRepository;
import org.unipi.adopet.repository.mongodb.ShelterRepository;
import org.unipi.adopet.repository.mongodb.UserRepository;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReconciliationService {

    private static final int LIST_LIMIT = 100;

    private final Neo4jClient neo4j;
    private final AnimalRepository animalRepository;
    private final UserRepository userRepository;
    private final ShelterRepository shelterRepository;
    private final GraphOutboxRepository graphOutboxRepository;
    private final GraphOutboxWriter graphOutboxWriter;

    /** Everything the check compares, loaded once. Favourites are "adopterId|animalId" pairs. */
    private record Snapshot(Map<String, String> mongoAnimals, Map<String, String> graphAnimals,
                            Set<String> mongoAdopters, Set<String> graphAdopters,
                            Set<String> mongoFavorites, Set<String> graphFavorites) {
    }

    public ReconciliationReport check() {
        Snapshot s = load();
        Set<String> statusMismatches = s.mongoAnimals().entrySet().stream()
                .filter(e -> s.graphAnimals().containsKey(e.getKey())
                        && !Objects.equals(e.getValue(), s.graphAnimals().get(e.getKey())))
                .map(Map.Entry::getKey)
                .collect(Collectors.toCollection(TreeSet::new));
        ReconciliationReport.Section animals = section(s.mongoAnimals().keySet(), s.graphAnimals().keySet());
        ReconciliationReport.Section adopters = section(s.mongoAdopters(), s.graphAdopters());
        ReconciliationReport.Section favorites = section(s.mongoFavorites(), s.graphFavorites());
        List<String> staleCopies = staleShelterCopies();
        long pending = graphOutboxRepository.countByStatus(OutboxStatus.PENDING);
        long failed = graphOutboxRepository.countByStatus(OutboxStatus.FAILED);

        boolean clean = animals.missingCount() + animals.extraCount() + adopters.missingCount() + adopters.extraCount()
                + favorites.missingCount() + favorites.extraCount() + statusMismatches.size() + staleCopies.size() + failed == 0;
        ReconciliationReport report = new ReconciliationReport(Instant.now(), animals, limit(statusMismatches),
                adopters, favorites, staleCopies, pending, failed, clean);
        log.info("Reconciliation: animals {} missing / {} extra / {} status; adopters {} / {}; favourites {} / {}; "
                        + "stale shelter copies {}; outbox {} pending / {} failed",
                animals.missingCount(), animals.extraCount(), statusMismatches.size(),
                adopters.missingCount(), adopters.extraCount(), favorites.missingCount(), favorites.extraCount(),
                staleCopies.size(), pending, failed);
        return report;
    }

    /** Queues outbox entries for every difference, then returns a fresh report. */

    public ReconciliationReport repair() {
        Snapshot s = load();

        // Animals: missing or with another status -> upsert from MongoDB.
        Set<String> animalIds = new HashSet<>(minus(s.mongoAnimals().keySet(), s.graphAnimals().keySet()));
        s.mongoAnimals().forEach((id, status) -> {
            if (s.graphAnimals().containsKey(id) && !Objects.equals(status, s.graphAnimals().get(id))) {
                animalIds.add(id);
            }
        });
        animalRepository.findAllById(animalIds).forEach(graphOutboxWriter::animalUpserted);

        // Animals only in the graph: no MongoDB change to pair with, so delete them directly.
        Set<String> extraAnimals = minus(s.graphAnimals().keySet(), s.mongoAnimals().keySet());
        if (!extraAnimals.isEmpty()) {
            neo4j.query("MATCH (a:Animal) WHERE a.id IN $ids DETACH DELETE a").bind(extraAnimals).to("ids").run();
        }

        // Adopters.
        userRepository.findAllById(minus(s.mongoAdopters(), s.graphAdopters())).forEach(user -> {
            graphOutboxWriter.adopterUpserted(user.getId(), user.getName());
            if (user.getAdopterProfile() != null && user.getAdopterProfile().getPreferences() != null) {
                graphOutboxWriter.preferencesReplaced(user.getId(), user.getAdopterProfile().getPreferences().getTraits());
            }
        });
        minus(s.graphAdopters(), s.mongoAdopters()).forEach(graphOutboxWriter::adopterDeleted);

        // Favourites, only between nodes that already exist.
        for (String pair : minus(s.mongoFavorites(), s.graphFavorites())) {
            String[] ids = pair.split("\\|");
            if (s.graphAdopters().contains(ids[0]) && s.graphAnimals().containsKey(ids[1])) {
                graphOutboxWriter.favoriteAdded(ids[0], ids[1]);
            }
        }
        for (String pair : minus(s.graphFavorites(), s.mongoFavorites())) {
            String[] ids = pair.split("\\|");
            graphOutboxWriter.favoriteRemoved(ids[0], ids[1]);
        }

        // Give failed entries another round of attempts.
        graphOutboxRepository.retryFailed();

        return check();
    }

    @Scheduled(cron = "0 0 3 * * *")       // 03:00 every day
    public void nightly() {
        ReconciliationReport report = check();
        if (!report.clean()) {
            log.warn("Reconciliation found differences; see GET /api/v1/admin/consistency");
        }
    }

    private Snapshot load() {
        Map<String, String> mongoAnimals = animalRepository.findAllStatuses();

        Set<String> mongoAdopters = new HashSet<>();
        Set<String> mongoFavorites = new HashSet<>();
        for (User user : userRepository.findAdoptersWithFavorites()) {
            mongoAdopters.add(user.getId());
            if (user.getFavorites() != null) {
                user.getFavorites().forEach(animalId -> mongoFavorites.add(user.getId() + "|" + animalId));
            }
        }

        Map<String, String> graphAnimals = new HashMap<>();
        neo4j.query("MATCH (a:Animal) RETURN a.id AS id, a.status AS status").fetch().all()
                .forEach(row -> graphAnimals.put((String) row.get("id"), (String) row.get("status")));
        Set<String> graphAdopters = neo4j.query("MATCH (u:Adopter) RETURN u.id AS id").fetch().all().stream()
                .map(row -> (String) row.get("id")).collect(Collectors.toSet());
        Set<String> graphFavorites = neo4j.query("MATCH (u:Adopter)-[:FAVORITED]->(a:Animal) RETURN u.id AS u, a.id AS a")
                .fetch().all().stream()
                .map(row -> row.get("u") + "|" + row.get("a")).collect(Collectors.toSet());

        return new Snapshot(mongoAnimals, graphAnimals, mongoAdopters, graphAdopters, mongoFavorites, graphFavorites);
    }

    /** Shelters whose name differs from the copy inside at least one of their animals. */
    private List<String> staleShelterCopies() {
        Map<String, String> names = shelterRepository.findAll().stream()
                .collect(Collectors.toMap(Shelter::getId, Shelter::getName));
        return animalRepository.findShelterCopies().stream()
                .filter(key -> !Objects.equals(names.get(key.getString("id")), key.getString("name")))
                .map(key -> key.getString("id"))
                .distinct()
                .sorted()
                .limit(LIST_LIMIT)
                .toList();
    }

    private static ReconciliationReport.Section section(Set<String> inMongo, Set<String> inGraph) {
        Set<String> missing = minus(inMongo, inGraph);
        Set<String> extra = minus(inGraph, inMongo);
        return new ReconciliationReport.Section(inMongo.size(), inGraph.size(), missing.size(), extra.size(),
                limit(missing), limit(extra));
    }

    private static Set<String> minus(Collection<String> a, Collection<String> b) {
        Set<String> result = new TreeSet<>(a);
        result.removeAll(b);
        return result;
    }

    private static List<String> limit(Collection<String> ids) {
        return ids.stream().sorted().limit(LIST_LIMIT).toList();
    }
}
