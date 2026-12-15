package com.devconnect.DevConnect.model;

/**
 * Lifecycle stage of a {@link Project}. Persisted by name, not by ordinal, so that adding or
 * reordering values later does not reinterpret rows already in the database.
 */
public enum ProjectStatus {
    PLANNING,
    IN_PROGRESS,
    COMPLETED,
    ON_HOLD
}
