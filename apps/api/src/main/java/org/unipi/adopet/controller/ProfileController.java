package org.unipi.adopet.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.unipi.adopet.dto.request.ProfileRequest;
import org.unipi.adopet.dto.response.ProfileResponse;
import org.unipi.adopet.security.AuthenticatedUser;
import org.unipi.adopet.security.CurrentUser;
import org.unipi.adopet.service.ProfileService;
import org.unipi.adopet.util.ApiPaths;

@RestController
@RequestMapping(ApiPaths.PUBLIC + "/profile")
@RequiredArgsConstructor
public class ProfileController {

    private final ProfileService profileService;

    @GetMapping
    public ProfileResponse get(@CurrentUser AuthenticatedUser user) {
        return profileService.get(user.id());
    }

    @PutMapping
    public ProfileResponse update(@CurrentUser AuthenticatedUser user, @Valid @RequestBody ProfileRequest request) {
        return profileService.update(user.id(), request);
    }
}
