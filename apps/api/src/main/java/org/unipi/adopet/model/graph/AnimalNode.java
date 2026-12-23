package org.unipi.adopet.model.graph;

import java.util.HashSet;
import java.util.Set;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.data.neo4j.core.schema.Id;
import org.springframework.data.neo4j.core.schema.Node;
import org.springframework.data.neo4j.core.schema.Relationship;

@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@Node("Animal")
public class AnimalNode {

    @Id
    @EqualsAndHashCode.Include
    private String id;
    private String name;
    private String species;
    private String status;

    @ToString.Exclude
    @Relationship(type = "HAS_TRAIT")
    private Set<TraitNode> traits = new HashSet<>();

    @ToString.Exclude
    @Relationship(type = "OF_BREED")
    private BreedNode breed;
}