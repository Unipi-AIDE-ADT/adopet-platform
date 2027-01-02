package org.unipi.adopet.dto.request;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;

/** Filters of the Adopters tab; all optional. q searches in name and email; both dates are included. */
public record AdopterFilter(String q, String city, Boolean profileComplete,
                            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate registeredFrom,
                            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate registeredTo) {
}
