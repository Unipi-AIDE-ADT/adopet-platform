package org.unipi.adopet.repository.neo4j;

import org.springframework.data.neo4j.repository.Neo4jRepository;
import org.unipi.adopet.model.graph.BreedNode;

public interface BreedNodeRepository extends Neo4jRepository<BreedNode, String> {
}