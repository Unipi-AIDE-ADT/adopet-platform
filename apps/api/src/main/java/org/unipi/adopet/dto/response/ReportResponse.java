package org.unipi.adopet.dto.response;

import java.time.Instant;
import java.util.List;

/** A report with the time it was computed; cached reports keep their original time. */
public record ReportResponse<T>(Instant computedAt, List<T> rows) {
}
