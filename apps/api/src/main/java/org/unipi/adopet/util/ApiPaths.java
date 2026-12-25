package org.unipi.adopet.util;

/** URL prefixes, used by the controllers, the security rules and the OpenAPI groups. */
public final class ApiPaths {

    public static final String VERSION = "v1";
    public static final String PUBLIC = "/api/" + VERSION;
    public static final String STAFF = PUBLIC + "/staff";
    public static final String ADMIN = PUBLIC + "/admin";

    private ApiPaths() {
    }
}
