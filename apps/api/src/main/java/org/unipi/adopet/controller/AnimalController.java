package org.unipi.adopet.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.unipi.adopet.dto.request.AnimalSearchRequest;
import org.unipi.adopet.dto.response.AnimalDetailResponse;
import org.unipi.adopet.dto.response.AnimalSummaryResponse;
import org.unipi.adopet.dto.response.PageResponse;
import org.unipi.adopet.security.AuthenticatedUser;
import org.unipi.adopet.security.CurrentUser;
import org.unipi.adopet.service.AnimalService;
import org.unipi.adopet.util.ApiPaths;

@RestController
@RequestMapping(ApiPaths.PUBLIC + "/animals")
@RequiredArgsConstructor
public class AnimalController {

    private final AnimalService animalService;

    /** Guests too. Filters and paging come from query parameters; lat, lng and distanceKm search by distance. */
    @GetMapping
    public PageResponse<AnimalSummaryResponse> search(
            AnimalSearchRequest filters,
            @PageableDefault(size = 20, sort = "updatedAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return animalService.search(filters, pageable);
    }

    /** Guests too; adopters also get their match breakdown. */
    @GetMapping("/{id}")
    public AnimalDetailResponse detail(@PathVariable String id, @CurrentUser AuthenticatedUser user) {
        return animalService.detail(id, user);
    }
}
