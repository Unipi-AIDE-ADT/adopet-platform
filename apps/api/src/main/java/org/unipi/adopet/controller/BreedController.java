package org.unipi.adopet.controller;

import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.unipi.adopet.dto.response.BreedResponse;
import org.unipi.adopet.model.Breed;
import org.unipi.adopet.model.enums.Species;
import org.unipi.adopet.repository.BreedCatalog;
import org.unipi.adopet.util.ApiPaths;

@RestController
@RequestMapping(ApiPaths.PUBLIC + "/breeds")
@RequiredArgsConstructor
public class BreedController {

    private final BreedCatalog breedCatalog;

    @GetMapping
    public List<BreedResponse> list(@RequestParam(required = false) Species species) {
        List<Breed> breeds = species == null ? breedCatalog.all() : breedCatalog.bySpecies(species);
        return breeds.stream().map(b -> new BreedResponse(b.getName(), b.getSpecies())).toList();
    }
}
