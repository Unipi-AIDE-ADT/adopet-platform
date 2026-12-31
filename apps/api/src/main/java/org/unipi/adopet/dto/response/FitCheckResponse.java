package org.unipi.adopet.dto.response;

/** One line of the review screen: a requirement, whether the household meets it, and what was submitted. */
public record FitCheckResponse(String label, boolean ok, String detail) {
}
