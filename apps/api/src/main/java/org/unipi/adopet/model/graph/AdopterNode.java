package org.unipi.adopet.model.graph;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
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
@Node("Adopter")
public class AdopterNode {

    @Id
    @EqualsAndHashCode.Include
    private String id;
    private String name;

    @ToString.Exclude
    @Relationship(type = "FAVORITED")
    private Set<AnimalNode> favorites = new HashSet<>();

    @ToString.Exclude
    @Relationship(type = "ADOPTED")
    private List<AdoptedRelationship> adopted = new ArrayList<>();

    @ToString.Exclude
    @Relationship(type = "PREFERS")
    private Set<TraitNode> preferredTraits = new HashSet<>();
}