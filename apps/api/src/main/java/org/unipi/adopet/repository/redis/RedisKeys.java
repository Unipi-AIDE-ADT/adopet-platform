package org.unipi.adopet.repository.redis;
import java.time.Duration;

public final class RedisKeys { 
    /** Namespace of every key, so Adopet can share a Redis server with other applications. */
    private static final String PREFIX = "adopet:";
    
    // Redis key lifetimes
    public static final Duration ANIMAL_TTL = Duration.ofMinutes(10);
    public static final Duration SEARCH_TTL = Duration.ofMinutes(2);
    public static final Duration MATCH_TTL = Duration.ofMinutes(30);
    public static final Duration REC_TTL = Duration.ofMinutes(30);
    public static final Duration DASHBOARD_TTL = Duration.ofMinutes(1);
    public static final Duration ANALYTICS_TTL = Duration.ofHours(1);
    public static final Duration PHOTO_URL_TTL = Duration.ofMinutes(15);
    public static final Duration LOGIN_FAIL_TTL = Duration.ofMinutes(15);
    public static final Duration REVIEW_LOCK_TTL = Duration.ofMinutes(5);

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

    public static String refreshToken(String tokenHash) {
        return PREFIX + "refresh:" + tokenHash;
    }
    
    //new keys for redis cache(PhotoUrlCache)
    // public static String photo(String objectKey) {
    //     return PREFIX + "photo:" + objectKey;
    // }

    public static String loginFail(String email) {
        return PREFIX + "login:fail:" + email.toLowerCase();
    }

    public static String reviewLock(String applicationId) {
        return PREFIX + "lock:application:" + applicationId;
    }
}
