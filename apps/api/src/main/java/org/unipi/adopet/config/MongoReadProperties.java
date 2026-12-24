package org.unipi.adopet.config;

import com.mongodb.ReadPreference;
import org.springframework.boot.context.properties.ConfigurationProperties;

/** Read preferences that can change per environment. */
@ConfigurationProperties("adopet.mongodb")
public record MongoReadProperties(String listReadPreference, String analyticsReadPreference) {

    public MongoReadProperties {
        ReadPreference.valueOf(listReadPreference);
        ReadPreference.valueOf(analyticsReadPreference);
    }

    /** For animal list pages that are not cached in Redis. */
    public ReadPreference list() {
        return ReadPreference.valueOf(listReadPreference);
    }

    public ReadPreference analytics() {
        return ReadPreference.valueOf(analyticsReadPreference);
    }
}
