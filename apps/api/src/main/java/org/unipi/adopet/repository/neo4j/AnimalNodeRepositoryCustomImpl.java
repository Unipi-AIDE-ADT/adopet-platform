package org.unipi.adopet.repository.neo4j;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

import lombok.RequiredArgsConstructor;
import org.springframework.data.neo4j.core.Neo4jClient;
import org.unipi.adopet.dto.response.RecommendationResponse;
import org.unipi.adopet.dto.response.TasteResponse;

@RequiredArgsConstructor
public class    AnimalNodeRepositoryCustomImpl implements AnimalNodeRepositoryCustom {

    private static final String ALSO_LIKED = """
            MATCH (me:Adopter {id: $adopterId})-[:FAVORITED]->(:Animal)<-[:FAVORITED]-(peer:Adopter)
            WHERE peer <> me
            WITH me, collect(DISTINCT peer) AS peers
            UNWIND peers AS peer
            MATCH (peer)-[:FAVORITED]->(rec:Animal)
            WHERE rec.status = 'AVAILABLE' AND NOT (me)-[:FAVORITED|ADOPTED]->(rec)
            RETURN rec.id AS animalId, count(DISTINCT peer) AS score
            ORDER BY score DESC, animalId
            LIMIT $limit
            """;

    private static final String SIMILAR = """
            MATCH (a:Animal {id: $animalId})
            MATCH (other:Animal)
            WHERE other <> a AND other.status = 'AVAILABLE' AND other.species = a.species
            OPTIONAL MATCH (a)-[:HAS_TRAIT]->(t:Trait)<-[:HAS_TRAIT]-(other)
            WITH a, other, count(t) AS sharedTraits
            OPTIONAL MATCH (a)-[:OF_BREED]->(b:Breed)<-[:OF_BREED]-(other)
            WITH other, sharedTraits, count(b) AS sameBreed
            WHERE sharedTraits + sameBreed > 0
            RETURN other.id AS animalId, sharedTraits + sameBreed AS score
            ORDER BY score DESC, animalId
            LIMIT $limit
            """;

    private static final String FOR_YOU = """
            MATCH (me:Adopter {id: $adopterId})
            CALL (me) {
              MATCH (me)-[:PREFERS]->(t:Trait)
              RETURN t, 2 AS weight, 'You prefer ' + t.name AS reason
              UNION
              MATCH (me)-[:FAVORITED]->(:Animal)-[:HAS_TRAIT]->(t:Trait)
              RETURN DISTINCT t, 1 AS weight, 'Like animals you saved: ' + t.name AS reason
            }
            MATCH (t)<-[:HAS_TRAIT]-(rec:Animal)
            WHERE rec.status = 'AVAILABLE' AND NOT (me)-[:FAVORITED|ADOPTED]->(rec)
            WITH rec, sum(weight) AS score, collect(reason) AS reasons
            RETURN rec.id AS animalId, score, reasons
            ORDER BY score DESC, animalId
            LIMIT $limit
            """;

    private static final String ADOPTERS_LIKE_YOU = """
            MATCH (me:Adopter {id: $adopterId})-[:PREFERS]->(:Trait)<-[:PREFERS]-(peer:Adopter)
            WHERE peer <> me
            WITH DISTINCT peer
            MATCH (peer)-[r:ADOPTED]->(a:Animal)
            WHERE r.date >= date() - duration({years: 2})
            CALL (a) {
              MATCH (a)-[:OF_BREED]->(b:Breed)
              RETURN 'BREED' AS kind, b.name AS name
              UNION ALL
              MATCH (a)-[:HAS_TRAIT]->(t:Trait)
              RETURN 'TRAIT' AS kind, t.name AS name
            }
            RETURN kind, name, count(*) AS adoptions
            ORDER BY adoptions DESC, name
            LIMIT $limit
            """;

    private static final String OVERLOOKED = """
            UNWIND $animalIds AS animalId
            MATCH (a:Animal {id: animalId})
            OPTIONAL MATCH (a)<-[f:FAVORITED]-(:Adopter)
            RETURN a.id AS animalId, count(f) AS score
            ORDER BY score ASC, animalId
            LIMIT $limit
            """;

    private final Neo4jClient neo4j;

    @Override
    public List<RecommendationResponse> alsoLiked(String adopterId, int limit) {
        return scored(ALSO_LIKED, Map.of("adopterId", adopterId, "limit", limit), "Saved by adopters like you");
    }

    @Override
    public List<RecommendationResponse> similar(String animalId, int limit) {
        return scored(SIMILAR, Map.of("animalId", animalId, "limit", limit), "Similar traits and breed");
    }

    @Override
    public List<RecommendationResponse> overlooked(Collection<String> animalIds, int limit) {
        return scored(OVERLOOKED, Map.of("animalIds", new ArrayList<>(animalIds), "limit", limit), "Few adopters saved it");
    }

    @Override
    public List<RecommendationResponse> forYou(String adopterId, int limit) {
        return List.copyOf(neo4j.query(FOR_YOU)
                .bindAll(Map.of("adopterId", adopterId, "limit", limit))
                .fetchAs(RecommendationResponse.class)
                .mappedBy((types, row) -> new RecommendationResponse(
                        row.get("animalId").asString(),
                        row.get("score").asLong(),
                        row.get("reasons").asList(value -> value.asString())))
                .all());
    }

    @Override
    public List<TasteResponse> adoptersLikeYouAdopted(String adopterId, int limit) {
        return List.copyOf(neo4j.query(ADOPTERS_LIKE_YOU)
                .bindAll(Map.of("adopterId", adopterId, "limit", limit))
                .fetchAs(TasteResponse.class)
                .mappedBy((types, row) -> new TasteResponse(
                        row.get("kind").asString(), row.get("name").asString(), row.get("adoptions").asLong()))
                .all());
    }

    /** For queries that return animalId and score; every row gets the same reason. */
    private List<RecommendationResponse> scored(String cypher, Map<String, Object> params, String reason) {
        return List.copyOf(neo4j.query(cypher)
                .bindAll(params)
                .fetchAs(RecommendationResponse.class)
                .mappedBy((types, row) -> new RecommendationResponse(
                        row.get("animalId").asString(), row.get("score").asLong(), List.of(reason)))
                .all());
    }
}
