package org.unipi.adopet.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.unipi.adopet.dto.request.SubmitApplicationRequest;
import org.unipi.adopet.dto.response.ApplicationResponse;
import org.unipi.adopet.dto.response.SubmitApplicationResponse;
import org.unipi.adopet.security.AuthenticatedUser;
import org.unipi.adopet.security.CurrentUser;
import org.unipi.adopet.service.ApplicationService;
import org.unipi.adopet.util.ApiPaths;

import java.util.List;

@RestController
@RequestMapping(ApiPaths.PUBLIC)
@RequiredArgsConstructor
public class AdopterApplicationController {

    private final ApplicationService applicationService;

    @PostMapping("/applications")
    @ResponseStatus(HttpStatus.CREATED)
    public SubmitApplicationResponse submit(@CurrentUser AuthenticatedUser user,
                                            @Valid @RequestBody SubmitApplicationRequest request) {
        return applicationService.submit(user.id(), request);
    }

    @GetMapping("/applications")
    public List<ApplicationResponse> mine(@CurrentUser AuthenticatedUser user) {
        return applicationService.mine(user.id());
    }

    @PostMapping("/applications/{id}/withdraw")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void withdraw(@CurrentUser AuthenticatedUser user, @PathVariable String id) {
        applicationService.withdraw(user.id(), id);
    }
    @GetMapping("/adoptions")
    public List<ApplicationResponse> adoptions(@CurrentUser AuthenticatedUser user) {
        return applicationService.adoptions(user.id());
    }


}
