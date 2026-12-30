package org.unipi.adopet.sync;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.data.neo4j.core.Neo4jClient;
import org.springframework.stereotype.Component;
import org.unipi.adopet.model.enums.Trait;
import org.unipi.adopet.repository.BreedCatalog;

/** Creates the graph constraints and the Trait and Breed nodes at startup. Safe to repeat. */
@Slf4j
@Component
@RequiredArgsConstructor
public class GraphSchemaInitializer implements ApplicationRunner {

    private static final List<String> SCHEMA = List.of(
            "CREATE CONSTRAINT animal_id_unique IF NOT EXISTS FOR (a:Animal) REQUIRE a.id IS UNIQUE",
            "CREATE CONSTRAINT adopter_id_unique IF NOT EXISTS FOR (u:Adopter) REQUIRE u.id IS UNIQUE",
            "CREATE CONSTRAINT trait_name_unique IF NOT EXISTS FOR (t:Trait) REQUIRE t.name IS UNIQUE",
            "DROP CONSTRAINT breed_name_unique IF EXISTS",
            "CREATE CONSTRAINT breed_name_species_unique IF NOT EXISTS FOR (b:Breed) REQUIRE (b.name, b.species) IS UNIQUE",
            "CREATE INDEX animal_status_idx IF NOT EXISTS FOR (a:Animal) ON (a.status)");

    private final Neo4jClient neo4j;
    private final BreedCatalog breedCatalog;

    @Override
    public void run(ApplicationArguments args) {
        long start = System.currentTimeMillis();
        log.info("Creating the graph schema in Neo4j");
        SCHEMA.forEach(statement -> neo4j.query(statement).run());

        List<String> traits = Arrays.stream(Trait.values()).map(Enum::name).toList();
        neo4j.query("UNWIND $names AS name MERGE (:Trait {name: name})")
                .bind(traits).to("names")
                .run();

        List<Map<String, Object>> breeds = breedCatalog.all().stream()
                .map(b -> Map.<String, Object>of("name", b.getName(), "species", b.getSpecies().name()))
                .toList();
        neo4j.query("UNWIND $rows AS row MERGE (:Breed {name: row.name, species: row.species})")
                .bind(breeds).to("rows")
                .run();

        log.info("Graph schema ready in {} ms: {} traits, {} breeds",
                System.currentTimeMillis() - start, traits.size(), breeds.size());
    }
}
