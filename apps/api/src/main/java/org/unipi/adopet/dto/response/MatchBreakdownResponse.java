package org.unipi.adopet.dto.response;

import java.util.List;

/** The match % and how it was reached. excluded = a hard rule failed; reason says which. */
public record MatchBreakdownResponse(int score, boolean excluded, String reason, List<Part> parts) {

    public record Part(String label, int points, int max) {
    }

    public static MatchBreakdownResponse excluded(String reason) {
        return new MatchBreakdownResponse(0, true, reason, List.of());
    }
}
