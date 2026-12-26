package org.unipi.adopet.repository.redis;

public final class RedisKeys { 
    
    /** Namespace of every key, so Adopet can share a Redis server with other applications. */
    private static final String PREFIX = "adopet:";

    public static final String SEARCH_GENERATION = PREFIX + "search:generation";

    private RedisKeys() {
    }

    public static String animal(String animalId) {
        return PREFIX + "animal:" + animalId;
    }

    public static String search(long generation, String hash) {
        return PREFIX + "search:" + generation + ":" + hash;
    }

    public static String match(String userId) {
        return PREFIX + "match:" + userId;
    }

     public static String rec(String userId, String list) {
        return PREFIX + "recommendation:" + userId + ":" + list;
    }

    public static String dashboard(String shelterId) {
        return PREFIX + "dashboard:" + shelterId;
    }

    public static String analytics(String scope, String report) {
        return PREFIX + "analytics:" + scope + ":" + report;
    }

    public static String photo(String objectKey) {
        return PREFIX + "photo:" + objectKey;
    }

    public static String refreshToken(String tokenHash) {
        return PREFIX + "refresh:" + tokenHash;
    }

    public static String loginFail(String email) {
        return PREFIX + "login:fail:" + email.toLowerCase();
    }

    public static String reviewLock(String applicationId) {
        return PREFIX + "lock:application:" + applicationId;
    }
}
