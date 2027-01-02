package org.unipi.adopet.repository.mongodb;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.geo.Circle;
import org.springframework.data.geo.Distance;
import org.springframework.data.geo.GeoResult;
import org.springframework.data.geo.Metrics;
import org.springframework.data.geo.Point;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.geo.GeoJsonPoint;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.NearQuery;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.support.PageableExecutionUtils;
import org.springframework.util.StringUtils;
import org.unipi.adopet.config.MongoReadProperties;
import org.unipi.adopet.dto.request.AnimalSearchRequest;
import org.unipi.adopet.dto.request.StaffAnimalFilter;
import org.unipi.adopet.model.Animal;
import org.unipi.adopet.util.Statuses;
import org.jspecify.annotations.Nullable;
import org.unipi.adopet.model.enums.AnimalStatus;
import java.time.Instant;

import org.unipi.adopet.model.embedded.MedicalRecord;
import org.unipi.adopet.model.embedded.Stay;
import org.springframework.data.mongodb.core.query.Update;
import java.util.Optional;

import org.bson.Document;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import java.util.Map;
import java.util.stream.Collectors;

import org.unipi.adopet.model.Shelter;

@RequiredArgsConstructor
public class AnimalRepositoryCustomImpl implements AnimalRepositoryCustom {

    private static final double EARTH_RADIUS_KM = 6378.1;

    private final MongoTemplate mongo;
    private final MongoReadProperties readProperties;

    @Override
    public Page<Animal> search(AnimalSearchRequest filters, Pageable pageable) {
        Query query = new Query(new Criteria().andOperator(parts(filters))).with(pageable);
        query.fields().exclude("medical", "stays", "attributes");       // the list does not show them
        useListPreference(query, pageable);
        List<Animal> content = mongo.find(query, Animal.class);
        return PageableExecutionUtils.getPage(content, pageable, () -> {
            Query count = Query.of(query).limit(-1).skip(-1);
            useListPreference(count, pageable);                         // Query.of does not copy it
            return mongo.count(count, Animal.class);
        });
    }
    @Override
    public Page<GeoResult<Animal>> searchNear(AnimalSearchRequest f, Pageable pageable) {
        NearQuery near = NearQuery.near(new GeoJsonPoint(f.lng(), f.lat()))
                .maxDistance(new Distance(f.distanceKm(), Metrics.KILOMETERS))
                .inKilometers()
                .spherical(true)
                .query(new Query(new Criteria().andOperator(parts(f))))
                .with(pageable);
        List<GeoResult<Animal>> content = mongo.query(Animal.class).near(near).all().getContent();

        return PageableExecutionUtils.getPage(content, pageable, () -> {
            List<Criteria> parts = parts(f);
            parts.add(Criteria.where("shelter.location").withinSphere(
                    new Circle(new Point(f.lng(), f.lat()), f.distanceKm() / EARTH_RADIUS_KM)));
            return mongo.count(new Query(new Criteria().andOperator(parts)), Animal.class);
        });
    }
    @Override
    public Page<Animal> findInShelter(String shelterId, StaffAnimalFilter filter, Pageable pageable) {
        Criteria criteria = Criteria.where("shelter._id").is(shelterId);
        if (filter.status() != null) {
            criteria.and("status").is(filter.status());
        }
        if (filter.species() != null) {
            criteria.and("species").is(filter.species());
        }
        if (StringUtils.hasText(filter.q())) {
            Pattern text = Pattern.compile(Pattern.quote(filter.q().trim()), Pattern.CASE_INSENSITIVE);
            criteria.orOperator(
                    Criteria.where("name").regex(text),
                    Criteria.where("breed").regex(text),
                    Criteria.where("_id").regex(text));
        }
        Query query = new Query(criteria).with(pageable);
        query.fields().exclude("medical", "stays", "attributes");
        List<Animal> content = mongo.find(query, Animal.class);
        return PageableExecutionUtils.getPage(content, pageable, () -> mongo.count(new Query(criteria), Animal.class));
    }
    @Override
    public void addMedicalRecord(String animalId, MedicalRecord record, Instant now) {
        mongo.updateFirst(Query.query(Criteria.where("_id").is(animalId)),
                new Update().push("medical.records", record).set("updatedAt", now).inc("version", 1),
                Animal.class);
    }

    @Override
    public boolean closeStay(String animalId, String outcomeType, @Nullable String outcomeSubtype, Instant now) {
        Query withOpenStay = Query.query(Criteria.where("_id").is(animalId)
                .and("stays").elemMatch(Criteria.where("outcomeDate").is(null)));
        Update close = new Update()
                .set("stays.$[open].outcomeDate", now)
                .set("stays.$[open].outcomeType", outcomeType)
                .set("stays.$[open].outcomeSubtype", outcomeSubtype)
                .set("status", AnimalStatus.CLOSED)
                .set("updatedAt", now)
                .inc("version", 1)
                .filterArray(Criteria.where("open.outcomeDate").is(null));
        return mongo.updateFirst(withOpenStay, close, Animal.class).getModifiedCount() == 1;
    }

    @Override
    public boolean openStay(String animalId, Stay stay, Instant now) {
        Query noOpenStay = Query.query(Criteria.where("_id").is(animalId)
                .and("stays").not().elemMatch(Criteria.where("outcomeDate").is(null)));
        Update intake = new Update()
                .push("stays", stay)
                .set("status", AnimalStatus.AVAILABLE)
                .set("updatedAt", now)
                .inc("version", 1);
        return mongo.updateFirst(noOpenStay, intake, Animal.class).getModifiedCount() == 1;
    }
    @Override
    public List<String> findAvailableIds(String shelterId) {
        Query available = Query.query(Criteria.where("shelter._id").is(shelterId).and("status").is(AnimalStatus.AVAILABLE));
        available.fields().include("_id");
        return mongo.find(available, Animal.class).stream().map(Animal::getId).toList();
    }


    @Override
    public Optional<Document> dashboardFigures(String shelterId, Instant monthStart) {

        Aggregation pipeline = Aggregation.newAggregation(
                Aggregation.match(Criteria.where("shelter._id").is(shelterId)),
                Aggregation.stage("""
            { $facet: {
                byStatus: [
                    { $group: { _id: "$status", count: { $sum: 1 } } }
                ],
                adoptionsThisMonth: [
                    { $unwind: "$stays" },
                    { $match: {
                        "stays.outcomeType": "Adoption",
                        "stays.outcomeDate": { $gte: { $date: "%s" } }
                    } },
                    { $count: "count" }
                ],
                averageStay: [
                    { $unwind: "$stays" },
                    { $match: { "stays.outcomeDate": { $ne: null } } },
                    { $group: {
                        _id: null,
                        days: { $avg: {
                            $divide: [
                                { $subtract: ["$stays.outcomeDate", "$stays.intakeDate"] },
                                86400000
                            ]
                        } }
                    } }
                ],
                incompleteListings: [
                    { $match: {
                        status: "AVAILABLE",
                        $or: [
                            { "photos.0": { $exists: false } },
                            { description: { $in: [null, ""] } }
                        ]
                    } },
                    { $count: "count" }
                ]
            } }
            """.formatted(monthStart))
        );

        return Optional.ofNullable(
                mongo.aggregate(pipeline, "animals", Document.class)
                        .getUniqueMappedResult()
        );
    }
    @Override
    public Map<String, Long> countInShelters() {
        return mongo.aggregate(Aggregation.newAggregation(
                                Aggregation.match(Criteria.where("status").in(Statuses.ADOPTABLE)),
                                Aggregation.stage("{ $group: { _id: '$shelter._id', inShelter: { $sum: 1 } } }")),
                        "animals", Document.class).getMappedResults().stream()
                .collect(Collectors.toMap(d -> d.getString("_id"), d -> ((Number) d.get("inShelter")).longValue()));
    }

    @Override
    public void updateShelterCopies(Shelter shelter) {
        mongo.updateMulti(Query.query(Criteria.where("shelter._id").is(shelter.getId())),
                new Update().set("shelter.name", shelter.getName()).set("shelter.city", shelter.getAddress().getCity())
                        .set("shelter.location", shelter.getLocation()).inc("version", 1),
                Animal.class);
    }

    @Override
    public List<String> findIdsByShelter(String shelterId) {
        Query ids = Query.query(Criteria.where("shelter._id").is(shelterId));
        ids.fields().include("_id");
        return mongo.find(ids, Animal.class).stream().map(Animal::getId).toList();
    }

    @Override
    public Map<String, String> findAllStatuses() {
        Query all = new Query();
        all.fields().include("_id", "status");
        return mongo.find(all, Animal.class).stream().collect(Collectors.toMap(Animal::getId, a -> a.getStatus().name()));
    }

    @Override
    public List<Document> findShelterCopies() {
        return mongo.aggregate(Aggregation.newAggregation(
                                Aggregation.stage("{ $group: { _id: { id: '$shelter._id', name: '$shelter.name' } } }")),
                        "animals", Document.class).getMappedResults().stream()
                .map(d -> d.get("_id", Document.class))
                .toList();
    }



    /** Cached pages follow the connection string, so an old read is not kept in Redis; later pages are configurable. */
    private void useListPreference(Query query, Pageable pageable) {
        if (pageable.isPaged() && pageable.getPageNumber() >= CACHED_PAGES) {
            query.withReadPreference(readProperties.list());
        }
    }

    /** One condition per filter the user set; joined with $and. */
    static List<Criteria> parts(AnimalSearchRequest f) {
        List<Criteria> parts = new ArrayList<>();
        parts.add(Criteria.where("status").in(Statuses.ADOPTABLE));
        if (f.species() != null) {
            parts.add(Criteria.where("species").is(f.species()));
        }
        if (f.breed() != null && !f.breed().isBlank()) {
            parts.add(Criteria.where("breed").is(f.breed()));
        }
        if (f.animalSize() != null) {
            parts.add(Criteria.where("size").is(f.animalSize()));
        }
        if (f.traits() != null && !f.traits().isEmpty()) {
            parts.add(Criteria.where("traits").all(f.traits()));
        }
        LocalDate today = LocalDate.now();
        if (f.minAgeMonths() != null) {
            parts.add(Criteria.where("birthDate").lte(today.minusMonths(f.minAgeMonths())));
        }
        if (f.maxAgeMonths() != null) {
            parts.add(Criteria.where("birthDate").gt(today.minusMonths(f.maxAgeMonths() + 1L)));
        }
        return parts;
    }
}
