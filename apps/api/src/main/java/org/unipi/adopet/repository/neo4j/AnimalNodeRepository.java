package org.unipi.adopet.repository.neo4j;

import org.springframework.data.neo4j.repository.Neo4jRepository;
import org.unipi.adopet.model.graph.AnimalNode;

public interface AnimalNodeRepository extends Neo4jRepository<AnimalNode, String>, AnimalNodeRepositoryCustom {
}
