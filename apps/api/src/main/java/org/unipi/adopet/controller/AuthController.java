package org.unipi.adopet.controller;

import java.util.Set;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.unipi.adopet.dto.request.LoginRequest;
import org.unipi.adopet.dto.request.RegisterRequest;
import org.unipi.adopet.dto.response.MeResponse;
import org.unipi.adopet.model.enums.Role;
import org.unipi.adopet.security.AuthCookies;
import org.unipi.adopet.security.AuthenticatedUser;
import org.unipi.adopet.security.CurrentUser;
import org.unipi.adopet.security.SignInResult;
import org.unipi.adopet.service.AuthService;
import org.unipi.adopet.util.ApiPaths;

@RestController
@RequestMapping(ApiPaths.PUBLIC + "/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final AuthCookies authCookies;
    @Operation(summary = "Register an adopter",
            description = "Creates an adopter account. It does not sign the user in.")
    @ApiResponse(responseCode = "201", description = "Account created")
    @ApiResponse(responseCode = "400", description = "Some fields are invalid")
    @ApiResponse(responseCode = "409", description = "The email is already registered")
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public MeResponse register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    /** Adopter app. */
    @PostMapping("/login")
    public MeResponse login(@Valid @RequestBody LoginRequest body, HttpServletResponse response) {
        return signIn(body, Set.of(Role.ADOPTER), response);
    }

    /** Admin console. */
    @PostMapping("/console/login")
    public MeResponse consoleLogin(@Valid @RequestBody LoginRequest body, HttpServletResponse response) {
        return signIn(body, Set.of(Role.STAFF, Role.ADMIN), response);
    }

    /** Gives a new access token to a browser that still has a valid refresh token. */
    @PostMapping("/refresh")
    public MeResponse refresh(@CookieValue(name = AuthCookies.REFRESH, required = false) String refreshToken,
                              HttpServletResponse response) {
        SignInResult result = authService.refresh(refreshToken);
        authCookies.writeAccess(response, result.accessToken());
        return MeResponse.of(result.user());
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(@CookieValue(name = AuthCookies.REFRESH, required = false) String refreshToken,
                       HttpServletResponse response) {
        authCookies.clear(response);
        authService.logout(refreshToken);
    }

    @GetMapping("/me")
    public MeResponse me(@CurrentUser AuthenticatedUser user) {
        return MeResponse.of(user);
    }

    private MeResponse signIn(LoginRequest body, Set<Role> allowedRoles, HttpServletResponse response) {
        SignInResult result = authService.login(body.email(), body.password(), allowedRoles);
        authCookies.writeAccess(response, result.accessToken());
        authCookies.writeRefresh(response, result.refreshToken());
        return MeResponse.of(result.user());
    }
}
