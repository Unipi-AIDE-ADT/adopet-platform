package org.unipi.adopet.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.mongodb.ReadPreference;
import org.junit.jupiter.api.Test;

class MongoReadPropertiesTest {

    @Test
    void readsTheConfiguredNames() {
        MongoReadProperties properties = new MongoReadProperties("nearest", "secondaryPreferred");

        assertThat(properties.list()).isEqualTo(ReadPreference.nearest());
        assertThat(properties.analytics()).isEqualTo(ReadPreference.secondaryPreferred());
    }

    @Test
    void rejectsAnUnknownName() {
        assertThatThrownBy(() -> new MongoReadProperties("closest", "secondaryPreferred"))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
