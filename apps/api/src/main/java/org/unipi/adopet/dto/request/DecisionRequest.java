package org.unipi.adopet.dto.request;

import jakarta.validation.constraints.Size;

/** The staff note shown to the adopter. Required when rejecting. */
public record DecisionRequest(@Size(max = 1000) String note) {
}
