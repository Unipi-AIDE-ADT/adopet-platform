package org.unipi.adopet.controller;

import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.unipi.adopet.dto.response.MatchResponse;
import org.unipi.adopet.security.AuthenticatedUser;
import org.unipi.adopet.security.CurrentUser;
import org.unipi.adopet.service.FavoriteService;
import org.unipi.adopet.util.ApiPaths;

@RestController
@RequestMapping(ApiPaths.PUBLIC + "/favorites")
@RequiredArgsConstructor
public class FavoriteController {

    private final FavoriteService favoriteService;

    @GetMapping
    public List<MatchResponse> list(@CurrentUser AuthenticatedUser user) {
        return favoriteService.list(user.id());
    }

    /** PUT because saving twice has the same effect as once. */
    @PutMapping("/{animalId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void save(@CurrentUser AuthenticatedUser user, @PathVariable String animalId) {
        favoriteService.save(user.id(), animalId);
    }

    @DeleteMapping("/{animalId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void unsave(@CurrentUser AuthenticatedUser user, @PathVariable String animalId) {
        favoriteService.unsave(user.id(), animalId);
    }
}
