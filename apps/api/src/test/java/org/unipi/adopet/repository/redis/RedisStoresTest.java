package org.unipi.adopet.repository.redis;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;

@SpringBootTest
class RedisStoresTest {

    @Autowired
    private StringRedisTemplate redis;
    @Autowired
    private MatchListStore matchListStore;
    @Autowired
    private LoginAttemptStore loginAttemptStore;
    @Autowired
    private ReviewLockStore reviewLockStore;

    @AfterEach
    void cleanUp() {
        redis.delete(RedisKeys.match("test-user"));
        redis.delete(RedisKeys.loginFail("test@example.com"));
        redis.delete(RedisKeys.reviewLock("test-app"));
    }

    @Test
    void matchListIsSortedBestFirstAndExpires() {
        matchListStore.save("test-user", Map.of("A1", 40.0, "A2", 90.0, "A3", 65.0));

        assertThat(matchListStore.page("test-user", 0, 2))
                .extracting(ZSetOperations.TypedTuple::getValue)
                .containsExactly("A2", "A3");
        assertThat(redis.getExpire(RedisKeys.match("test-user"))).isPositive();
    }

    @Test
    void fiveFailuresBlockTheEmail() {
        for (int i = 0; i < 4; i++) {
            loginAttemptStore.recordFailure("test@example.com");
        }
        assertThat(loginAttemptStore.isBlocked("test@example.com")).isFalse();

        loginAttemptStore.recordFailure("test@example.com");
        assertThat(loginAttemptStore.isBlocked("test@example.com")).isTrue();
    }

    @Test
    void onlyOneReviewerHoldsTheLock() {
        assertThat(reviewLockStore.acquire("test-app", "staff-1")).isTrue();
        assertThat(reviewLockStore.acquire("test-app", "staff-2")).isFalse();

        reviewLockStore.release("test-app", "staff-2");          // not the owner: no effect
        assertThat(reviewLockStore.holders(List.of("test-app"))).containsEntry("test-app", "staff-1");

        reviewLockStore.release("test-app", "staff-1");
        assertThat(reviewLockStore.holders(List.of("test-app"))).isEmpty();
    }

    @Test
    void theOwnerGetsTheFullTimeAgain() {
        reviewLockStore.acquire("test-app", "staff-1");
        redis.expire(RedisKeys.reviewLock("test-app"), Duration.ofSeconds(20));

        assertThat(reviewLockStore.acquire("test-app", "staff-2")).isFalse();
        assertThat(redis.getExpire(RedisKeys.reviewLock("test-app"))).isLessThanOrEqualTo(20);

        assertThat(reviewLockStore.acquire("test-app", "staff-1")).isTrue();
        assertThat(redis.getExpire(RedisKeys.reviewLock("test-app"))).isGreaterThan(20);
    }

    @Test
    void holdersListsOnlyLockedApplications() {
        reviewLockStore.acquire("test-app", "staff-1");

        assertThat(reviewLockStore.holders(List.of("test-other", "test-app")))
                .containsExactly(Map.entry("test-app", "staff-1"));
        assertThat(reviewLockStore.holders(List.of())).isEmpty();
    }

}
