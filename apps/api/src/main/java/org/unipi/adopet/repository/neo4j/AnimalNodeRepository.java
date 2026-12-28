package org.unipi.adopet.repository.neo4j;

import java.util.Collection;
import java.util.List;

import org.springframework.data.neo4j.repository.Neo4jRepository;
import org.springframework.data.neo4j.repository.query.Query;
import org.unipi.adopet.dto.response.RecommendationResponse;
import org.unipi.adopet.dto.response.TasteResponse;
import org.unipi.adopet.model.graph.AnimalNode;

/** Each query names its columns like the fields of the record it returns. */
public interface AnimalNodeRepository extends Neo4jRepository<AnimalNode, String> {

    @Query("""
            MATCH (me:Adopter {id: $adopterId})-[:FAVORITED]->(:Animal)<-[:FAVORITED]-(peer:Adopter)
            WHERE peer <> me
            WITH me, collect(DISTINCT peer) AS peers
            UNWIND peers AS peer
            MATCH (peer)-[:FAVORITED]->(rec:Animal)
            WHERE rec.status = 'AVAILABLE' AND NOT (me)-[:FAVORITED|ADOPTED]->(rec)
            RETURN rec.id AS animalId, count(DISTINCT peer) AS score, ['Saved by adopters like you'] AS reasons
            ORDER BY score DESC, animalId
            LIMIT $limit
            """)
    List<RecommendationResponse> alsoLiked(String adopterId, int limit);

    @Query("""
            MATCH (a:Animal {id: $animalId})
            MATCH (other:Animal)
            WHERE other <> a AND other.status = 'AVAILABLE' AND other.species = a.species
            OPTIONAL MATCH (a)-[:HAS_TRAIT]->(t:Trait)<-[:HAS_TRAIT]-(other)
            WITH a, other, count(t) AS sharedTraits
            OPTIONAL MATCH (a)-[:OF_BREED]->(b:Breed)<-[:OF_BREED]-(other)
            WITH other, sharedTraits, count(b) AS sameBreed
            WHERE sharedTraits + sameBreed > 0
            RETURN other.id AS animalId, sharedTraits + sameBreed AS score, ['Similar traits and breed'] AS reasons
            ORDER BY score DESC, animalId
            LIMIT $limit
            """)
    List<RecommendationResponse> similar(String animalId, int limit);

    @Query("""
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
            """)
    List<RecommendationResponse> forYou(String adopterId, int limit);

    @Query("""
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
            """)
    List<TasteResponse> adoptersLikeYouAdopted(String adopterId, int limit);

    @Query("""
            UNWIND $animalIds AS animalId
            MATCH (a:Animal {id: animalId})
            OPTIONAL MATCH (a)<-[f:FAVORITED]-(:Adopter)
            RETURN a.id AS animalId, count(f) AS score, ['Few adopters saved it'] AS reasons
            ORDER BY score ASC, animalId
            LIMIT $limit
            """)
    List<RecommendationResponse> overlooked(Collection<String> animalIds, int limit);
}
