package org.unipi.adopet.dto.response;

/** A breed or trait that similar adopters adopted, and how often. kind = BREED or TRAIT. */
public record TasteResponse(String kind, String name, long adoptions) {
}
