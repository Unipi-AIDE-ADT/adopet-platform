package org.unipi.adopet.security;

/** What the service returns after a sign-in or refresh. The controller puts the tokens in cookies. */
public record SignInResult(AuthenticatedUser user, String accessToken, String refreshToken) {
}
