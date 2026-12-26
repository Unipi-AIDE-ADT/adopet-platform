package org.unipi.adopet.security;

import java.time.Duration;

import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;
import org.unipi.adopet.config.JwtProperties;
import org.unipi.adopet.util.ApiPaths;

/** Writes the two sign-in cookies. JavaScript cannot read them, and other sites cannot send them. */
@Component
@RequiredArgsConstructor
public class AuthCookies {

    public static final String ACCESS = "ACCESS_TOKEN";
    public static final String REFRESH = "REFRESH_TOKEN";

    private static final String REFRESH_PATH = ApiPaths.PUBLIC + "/auth";

    private final JwtProperties properties;

    public void writeAccess(HttpServletResponse response, String token) {
        write(response, ACCESS, token, "/", properties.accessTtl());
    }

    /** Sent by the browser only to the auth endpoints. */
    public void writeRefresh(HttpServletResponse response, String token) {
        write(response, REFRESH, token, REFRESH_PATH, properties.refreshTtl());
    }

    public void clear(HttpServletResponse response) {
        write(response, ACCESS, "", "/", Duration.ZERO);
        write(response, REFRESH, "", REFRESH_PATH, Duration.ZERO);
    }

    private void write(HttpServletResponse response, String name, String value, String path, Duration lifetime) {
        ResponseCookie cookie = ResponseCookie.from(name, value)
                .httpOnly(true)
                .secure(properties.secureCookies())
                .sameSite("Strict")
                .path(path)
                .maxAge(lifetime)
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }
}
