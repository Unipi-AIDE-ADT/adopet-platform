package org.unipi.adopet.dto.response;

/** approvalRate is 0..1. */
public record ApprovalRateResponse(
        String shelterId, String shelterName, long decided, long approved,
        double approvalRate, Double averageHoursToDecision) {
}
