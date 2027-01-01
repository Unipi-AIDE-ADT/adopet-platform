package org.unipi.adopet.controller.admin;

import java.util.List;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.unipi.adopet.dto.request.ShelterRequest;
import org.unipi.adopet.dto.response.AdminShelterResponse;
import org.unipi.adopet.dto.response.ShelterResponse;
import org.unipi.adopet.service.ShelterService;
import org.unipi.adopet.util.ApiPaths;

@RestController
@RequestMapping(ApiPaths.ADMIN + "/shelters")
@RequiredArgsConstructor
public class ShelterAdminController {

    private final ShelterService shelterService;

    @GetMapping
    public List<AdminShelterResponse> list() {
        return shelterService.listForAdmin();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ShelterResponse create(@Valid @RequestBody ShelterRequest request) {
        return shelterService.create(request);
    }

    @PutMapping("/{id}")
    public ShelterResponse update(@PathVariable String id, @Valid @RequestBody ShelterRequest request) {
        return shelterService.update(id, request);
    }
}
