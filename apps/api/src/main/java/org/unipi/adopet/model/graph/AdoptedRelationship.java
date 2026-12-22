package org.unipi.adopet.model.graph;

import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.neo4j.core.schema.RelationshipId;
import org.springframework.data.neo4j.core.schema.RelationshipProperties;
import org.springframework.data.neo4j.core.schema.TargetNode;

/** ADOPTED has a property (date), so it needs its own class. */
@Data
@NoArgsConstructor
@AllArgsConstructor
@RelationshipProperties
public class AdoptedRelationship {

    @RelationshipId
    private Long relationshipId;      // Neo4j's internal id, set by Spring
    private LocalDate date;
    @TargetNode
    private AnimalNode animal;
}