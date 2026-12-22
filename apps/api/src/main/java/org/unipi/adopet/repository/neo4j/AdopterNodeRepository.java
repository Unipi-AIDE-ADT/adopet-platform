package org.unipi.adopet.repository.neo4j;

import org.springframework.data.neo4j.repository.Neo4jRepository;
import org.unipi.adopet.model.graph.AdopterNode;

public interface AdopterNodeRepository extends Neo4jRepository<AdopterNode, String> {
}