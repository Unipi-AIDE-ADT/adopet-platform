package org.unipi.adopet.model.enums;

/** Must match the "type" enum of the graph_outbox validator in db/mongodb/schema.js. */
public enum GraphOutboxType {
    ADOPTER_UPSERTED,
    ADOPTER_DELETED,
    PREFERENCES_REPLACED,
    FAVORITE_ADDED,
    FAVORITE_REMOVED,
    ANIMAL_UPSERTED,
    ANIMAL_STATUS_CHANGED,
    ADOPTION
}
