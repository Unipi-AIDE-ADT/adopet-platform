package org.unipi.adopet.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.unipi.adopet.model.User;
import org.unipi.adopet.model.enums.Role;
import org.unipi.adopet.repository.mongodb.UserRepository;
import org.unipi.adopet.repository.redis.LoginAttemptStore;
import org.unipi.adopet.repository.redis.RefreshTokenStore;
import org.unipi.adopet.security.JwtService;
import org.unipi.adopet.service.exception.TooManyAttemptsException;
import org.unipi.adopet.service.exception.UnauthorizedException;
import org.unipi.adopet.sync.GraphOutboxWriter;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    private static final String EMAIL = "giulia@example.com";
    private static final Set<Role> ADOPTERS = Set.of(Role.ADOPTER);

    @Mock
    private UserRepository userRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private GraphOutboxWriter graphOutboxWriter;
    @Mock
    private RefreshTokenStore refreshTokenStore;
    @Mock
    private JwtService jwtService;
    @Mock
    private LoginAttemptStore loginAttemptStore;
    @InjectMocks
    private AuthServiceImpl authService;

    @Test
    void aBlockedEmailIsRefusedBeforeThePasswordIsChecked() {
        when(loginAttemptStore.isBlocked(EMAIL)).thenReturn(true);

        assertThatThrownBy(() -> authService.login(EMAIL, "right", ADOPTERS)).isInstanceOf(TooManyAttemptsException.class);

        verifyNoInteractions(userRepository, passwordEncoder, refreshTokenStore);
    }

    @Test
    void aWrongPasswordIsCounted() {
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(giulia()));
        when(passwordEncoder.matches("wrong", "hash")).thenReturn(false);

        assertThatThrownBy(() -> authService.login(" Giulia@Example.com ", "wrong", ADOPTERS))
                .isInstanceOf(UnauthorizedException.class);

        verify(loginAttemptStore).recordFailure(EMAIL);
        verify(refreshTokenStore, never()).create(any());
    }

    @Test
    void anUnknownEmailIsCountedToo() {
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.login(EMAIL, "any", ADOPTERS)).isInstanceOf(UnauthorizedException.class);

        verify(loginAttemptStore).recordFailure(EMAIL);
    }

    @Test
    void aCorrectSignInResetsTheCounter() {
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(giulia()));
        when(passwordEncoder.matches("right", "hash")).thenReturn(true);
        when(refreshTokenStore.create("u1")).thenReturn("refresh");

        assertThat(authService.login(EMAIL, "right", ADOPTERS).refreshToken()).isEqualTo("refresh");

        verify(loginAttemptStore).reset(EMAIL);
        verify(loginAttemptStore, never()).recordFailure(any());
    }

    private static User giulia() {
        return User.builder().id("u1").email(EMAIL).name("Giulia").passwordHash("hash").role(Role.ADOPTER).build();
    }
}
