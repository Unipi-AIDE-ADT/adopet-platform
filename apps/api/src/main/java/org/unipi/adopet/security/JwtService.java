package org.unipi.adopet.security;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Optional;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.stereotype.Component;
import org.unipi.adopet.config.JwtProperties;
import org.unipi.adopet.model.enums.Role;

/** Creates and checks access tokens: signed JWTs (HS256) that hold the signed-in user. */
@Component
public class JwtService {

    private static final String ISSUER = "adopet";

    private final JwtEncoder encoder;
    private final NimbusJwtDecoder decoder;
    private final JwtProperties properties;

    public JwtService(JwtProperties properties) {
        SecretKey key = new SecretKeySpec(properties.secret().getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        this.encoder = NimbusJwtEncoder.withSecretKey(key).algorithm(MacAlgorithm.HS256).build();
        this.decoder = NimbusJwtDecoder.withSecretKey(key).macAlgorithm(MacAlgorithm.HS256).build();
        this.decoder.setJwtValidator(JwtValidators.createDefaultWithIssuer(ISSUER));
        this.properties = properties;
    }

    public String create(AuthenticatedUser user) {
        Instant now = Instant.now();
        JwtClaimsSet.Builder claims = JwtClaimsSet.builder()
                .issuer(ISSUER)
                .subject(user.id())
                .issuedAt(now)
                .expiresAt(now.plus(properties.accessTtl()))
                .claim("email", user.email())
                .claim("name", user.name())
                .claim("role", user.role().name());
        if (user.shelterId() != null) {
            claims.claim("shelterId", user.shelterId()).claim("shelterName", user.shelterName());
        }
        return encoder.encode(JwtEncoderParameters.from(claims.build())).getTokenValue();
    }

    /** Empty if the token was changed, has expired or was signed with another secret. */
    public Optional<AuthenticatedUser> read(String token) {
        try {
            Jwt jwt = decoder.decode(token);
            return Optional.of(new AuthenticatedUser(jwt.getSubject(),
                    jwt.getClaimAsString("email"), jwt.getClaimAsString("name"),
                    Role.valueOf(jwt.getClaimAsString("role")),
                    jwt.getClaimAsString("shelterId"), jwt.getClaimAsString("shelterName")));
        } catch (JwtException e) {
            return Optional.empty();
        }
    }
}
