package org.unipi.adopet.repository.neo4j;

import org.springframework.data.neo4j.repository.Neo4jRepository;
import org.unipi.adopet.model.graph.TraitNode;

public interface TraitNodeRepository extends Neo4jRepository<TraitNode, String> {
}