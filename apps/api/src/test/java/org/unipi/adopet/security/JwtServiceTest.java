package org.unipi.adopet.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Duration;

import org.junit.jupiter.api.Test;
import org.unipi.adopet.config.JwtProperties;
import org.unipi.adopet.model.enums.Role;

class JwtServiceTest {

    private static final AuthenticatedUser PAOLO =
            new AuthenticatedUser("u1", "paolo@example.org", "Paolo Neri", Role.STAFF, "S017", "Austin Pets Alive!");

    private final JwtService service = service("a".repeat(32), Duration.ofMinutes(15));

    @Test
    void readsBackTheUser() {
        assertThat(service.read(service.create(PAOLO))).contains(PAOLO);
        AuthenticatedUser adopter = new AuthenticatedUser("u2", "giulia@example.com", "Giulia", Role.ADOPTER, null, null);
        assertThat(service.read(service.create(adopter))).contains(adopter);
    }

    @Test
    void rejectsForgedExpiredAndInvalidTokens() {
        assertThat(service.read(service("b".repeat(32), Duration.ofMinutes(15)).create(PAOLO))).isEmpty();
        assertThat(service.read("not a token")).isEmpty();
        assertThat(service.read("")).isEmpty();
    }

    @Test
    void shortSecretIsRefused() {
        assertThatThrownBy(() -> service("short", Duration.ofMinutes(15))).isInstanceOf(IllegalArgumentException.class);
    }

    private static JwtService service(String secret, Duration accessTtl) {
        return new JwtService(new JwtProperties(secret, accessTtl, Duration.ofDays(7), false));
    }
}
