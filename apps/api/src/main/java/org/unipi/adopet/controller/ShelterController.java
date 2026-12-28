package org.unipi.adopet.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.unipi.adopet.dto.response.ShelterResponse;
import org.unipi.adopet.service.ShelterService;
import org.unipi.adopet.util.ApiPaths;

@RestController
@RequestMapping(ApiPaths.PUBLIC + "/shelters")
@RequiredArgsConstructor
public class ShelterController {

    private final ShelterService shelterService;

    @GetMapping("/{id}")
    public ShelterResponse get(@PathVariable String id) {
        return shelterService.get(id);
    }
}
