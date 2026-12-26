package org.unipi.adopet.service;

import java.util.Set;

import org.unipi.adopet.dto.request.RegisterRequest;
import org.unipi.adopet.dto.response.MeResponse;
import org.unipi.adopet.model.enums.Role;
import org.unipi.adopet.security.SignInResult;

public interface AuthService {

    MeResponse register(RegisterRequest request);

    /** Accepts only accounts whose role is in allowedRoles. */
    SignInResult login(String email, String password, Set<Role> allowedRoles);

    /** A new access token for the user as stored now, so a changed role or shelter takes effect here. */
    SignInResult refresh(String refreshToken);

    void logout(String refreshToken);
}
