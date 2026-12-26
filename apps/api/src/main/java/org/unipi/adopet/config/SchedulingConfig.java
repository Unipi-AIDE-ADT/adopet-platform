package org.unipi.adopet.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/** Turns on @Scheduled methods (the outbox retry job, the nightly reconciliation). */
@Configuration
@EnableScheduling
public class SchedulingConfig {
}
