package org.unipi.adopet.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.unipi.adopet.dto.request.SubmitApplicationRequest;
import org.unipi.adopet.dto.response.SubmitApplicationResponse;
import org.unipi.adopet.security.AuthenticatedUser;
import org.unipi.adopet.security.CurrentUser;
import org.unipi.adopet.service.ApplicationService;
import org.unipi.adopet.util.ApiPaths;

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
}
