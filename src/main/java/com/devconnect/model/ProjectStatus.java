package com.devconnect.model;

/**
 * The allowed states of a Project.
 *
 * Using an enum (instead of a plain String) means only these three values
 * are possible — a typo like "OPNE" is rejected instead of being saved.
 * Stored in the database as text ("OPEN") because of @Enumerated(EnumType.STRING).
 */
public enum ProjectStatus {
    OPEN,
    IN_PROGRESS,
    COMPLETED,
    CANCELLED
}
