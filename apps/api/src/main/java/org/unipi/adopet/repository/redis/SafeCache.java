package org.unipi.adopet.repository.redis;

import java.util.function.Supplier;

import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;

/** A cache only saves time: when Redis fails, the request continues without it. */
@Slf4j
final class SafeCache {

    private SafeCache() {
    }

    /** The cached value, or "empty" when Redis fails. */
    static <T> T read(Supplier<T> command, T empty) {
        try {
            return command.get();
        } catch (DataAccessException e) {
            log.warn("Cache read skipped, Redis failed: {}", e.getMessage());
            return empty;
        }
    }

    static void write(Runnable command) {
        try {
            command.run();
        } catch (DataAccessException e) {
            log.warn("Cache write skipped, Redis failed: {}", e.getMessage());
        }
    }
}
