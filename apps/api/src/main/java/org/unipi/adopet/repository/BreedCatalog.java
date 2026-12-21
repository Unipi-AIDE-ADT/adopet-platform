package org.unipi.adopet.repository;

import java.io.IOException;
import java.io.InputStream;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.unipi.adopet.model.Breed;
import org.unipi.adopet.model.enums.Species;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

/** The breed list from data/breeds.json, loaded once at startup. A breed is identified by its species and name. */
@Component
public class BreedCatalog {

    private final Map<Species, Map<String, Breed>> bySpecies = new EnumMap<>(Species.class);

    @Autowired
    public BreedCatalog(ObjectMapper json) throws IOException {
        this(read(json));
    }

    BreedCatalog(List<Breed> breeds) {
        for (Breed breed : breeds) {
            if (breed.getSpecies() == null || breed.getName() == null || breed.getName().isBlank()) {
                throw new IllegalStateException("Invalid entry in breeds.json: " + breed);
            }
            bySpecies.computeIfAbsent(breed.getSpecies(), s -> new TreeMap<>()).putIfAbsent(breed.getName(), breed);
        }
    }

    private static List<Breed> read(ObjectMapper json) throws IOException {
        try (InputStream in = new ClassPathResource("data/breeds.json").getInputStream()) {
            return json.readValue(in, new TypeReference<List<Breed>>() {
            });
        }
    }

    public List<Breed> all() {
        return bySpecies.values().stream()
                .flatMap(breeds -> breeds.values().stream())
                .sorted(Comparator.comparing(Breed::getName).thenComparing(Breed::getSpecies))
                .toList();
    }

    public List<Breed> bySpecies(Species species) {
        return List.copyOf(bySpecies.getOrDefault(species, Map.of()).values());
    }

    public boolean exists(Species species, String name) {
        return species != null && name != null && bySpecies.getOrDefault(species, Map.of()).containsKey(name);
    }
}
