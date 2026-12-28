package org.unipi.adopet.controller;

import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.unipi.adopet.dto.response.RecommendedAnimalResponse;
import org.unipi.adopet.dto.response.TasteResponse;
import org.unipi.adopet.security.AuthenticatedUser;
import org.unipi.adopet.security.CurrentUser;
import org.unipi.adopet.service.RecommendationService;
import org.unipi.adopet.util.ApiPaths;

@RestController
@RequestMapping(ApiPaths.PUBLIC + "/recommendations")
@RequiredArgsConstructor
public class RecommendationController {

    private final RecommendationService recommendationService;

    @GetMapping("/for-you")
    public List<RecommendedAnimalResponse> forYou(@CurrentUser AuthenticatedUser user) {
        return recommendationService.forYou(user.id());
    }

    @GetMapping("/also-liked")
    public List<RecommendedAnimalResponse> alsoLiked(@CurrentUser AuthenticatedUser user) {
        return recommendationService.alsoLiked(user.id());
    }

    @GetMapping("/adopters-like-you")
    public List<TasteResponse> adoptersLikeYou(@CurrentUser AuthenticatedUser user) {
        return recommendationService.adoptersLikeYou(user.id());
    }
}
