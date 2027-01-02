package org.unipi.adopet.service.impl;

import java.time.Instant;
import java.util.Optional;
import java.util.Set;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.unipi.adopet.dto.request.RegisterRequest;
import org.unipi.adopet.dto.response.MeResponse;
import org.unipi.adopet.model.User;
import org.unipi.adopet.model.enums.Role;
import org.unipi.adopet.repository.mongodb.UserRepository;
import org.unipi.adopet.repository.redis.LoginAttemptStore;
import org.unipi.adopet.repository.redis.RefreshTokenStore;
import org.unipi.adopet.security.AuthenticatedUser;
import org.unipi.adopet.security.JwtService;
import org.unipi.adopet.security.SignInResult;
import org.unipi.adopet.service.AuthService;
import org.unipi.adopet.service.exception.ConflictException;
import org.unipi.adopet.service.exception.TooManyAttemptsException;
import org.unipi.adopet.service.exception.UnauthorizedException;
import org.unipi.adopet.sync.GraphOutboxWriter;
import org.unipi.adopet.util.AfterCommit;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final GraphOutboxWriter graphOutboxWriter;
    private final RefreshTokenStore refreshTokenStore;
    private final JwtService jwtService;
    private final LoginAttemptStore loginAttemptStore;

    @Override
    @Transactional
    public MeResponse register(RegisterRequest request) {
        String email = request.email().trim().toLowerCase();
        if (userRepository.existsByEmail(email)) {
            throw new ConflictException("An account with this email already exists");
        }
        User adopter = User.builder()
                .email(email)
                .name(request.name().trim())
                .passwordHash(passwordEncoder.encode(request.password()))
                .role(Role.ADOPTER)
                .createdAt(Instant.now())
                .build();
        User saved = userRepository.insert(adopter);
        graphOutboxWriter.adopterUpserted(saved.getId(), saved.getName());
        AfterCommit.run(() -> log.info("Adopter registered: user {}", saved.getId()));
        return MeResponse.of(saved);
    }

    @Override
    public SignInResult login(String rawEmail, String password, Set<Role> allowedRoles) {
        String email = rawEmail.trim().toLowerCase();
        if (loginAttemptStore.isBlocked(email)) {
            throw new TooManyAttemptsException("Too many failed sign-ins. Try again in 15 minutes.");
        }
        User user = userRepository.findByEmail(email).orElse(null);
        if (user == null
                || !passwordEncoder.matches(password, user.getPasswordHash())
                || !allowedRoles.contains(user.getRole())) {
            log.warn("Sign-in refused: {}", user == null ? "unknown email" : "user " + user.getId());
            loginAttemptStore.recordFailure(email);
            throw new UnauthorizedException("Wrong email or password");
        }
        loginAttemptStore.reset(email);
        SignInResult result = signIn(user, refreshTokenStore.create(user.getId()));
        log.info("Signed in: user {} ({})", user.getId(), user.getRole());
        return result;
    }

    @Override
    public SignInResult refresh(String refreshToken) {
        User user = Optional.ofNullable(refreshToken)
                .flatMap(refreshTokenStore::findUserId)
                .flatMap(userRepository::findById)
                .orElseThrow(() -> new UnauthorizedException("Sign in again"));
        return signIn(user, refreshToken);
    }

    @Override
    public void logout(String refreshToken) {
        if (refreshToken != null) {
            refreshTokenStore.delete(refreshToken);
        }
    }

    private SignInResult signIn(User user, String refreshToken) {
        AuthenticatedUser signedIn = AuthenticatedUser.of(user);
        return new SignInResult(signedIn, jwtService.create(signedIn), refreshToken);
    }
}
