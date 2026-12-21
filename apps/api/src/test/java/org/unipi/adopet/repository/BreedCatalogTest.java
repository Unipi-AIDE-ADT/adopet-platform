package org.unipi.adopet.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.unipi.adopet.model.Breed;
import org.unipi.adopet.model.enums.Species;
import tools.jackson.databind.json.JsonMapper;

class BreedCatalogTest {

    private final BreedCatalog catalog = new BreedCatalog(List.of(
            new Breed("Mixed Breed", Species.DOG),
            new Breed("Labrador Retriever Mix", Species.DOG),
            new Breed("Mixed Breed", Species.CAT),
            new Breed("Domestic Shorthair", Species.CAT)));

    @Test
    void sameNameIsKeptForEachSpecies() {
        assertThat(catalog.bySpecies(Species.DOG)).extracting(Breed::getName)
                .containsExactly("Labrador Retriever Mix", "Mixed Breed");
        assertThat(catalog.bySpecies(Species.CAT)).extracting(Breed::getName)
                .containsExactly("Domestic Shorthair", "Mixed Breed");
        assertThat(catalog.all()).hasSize(4);
    }

    @Test
    void existsChecksSpeciesAndName() {
        assertThat(catalog.exists(Species.DOG, "Labrador Retriever Mix")).isTrue();
        assertThat(catalog.exists(Species.CAT, "Labrador Retriever Mix")).isFalse();
        assertThat(catalog.exists(Species.DOG, "labrador retriever mix")).isFalse();
        assertThat(catalog.exists(null, "Mixed Breed")).isFalse();
        assertThat(catalog.exists(Species.DOG, null)).isFalse();
    }

    @Test
    void speciesWithoutBreedsGivesEmptyList() {
        assertThat(catalog.bySpecies(Species.BIRD)).isEmpty();
    }

    @Test
    void entryWithoutSpeciesIsRejected() {
        assertThatThrownBy(() -> new BreedCatalog(List.of(new Breed("Mixed Breed", null))))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void loadsBreedsJson() throws Exception {
        BreedCatalog fromFile = new BreedCatalog(JsonMapper.builder().build());
        assertThat(fromFile.exists(Species.CAT, "Mixed Breed")).isTrue();
    }
}
