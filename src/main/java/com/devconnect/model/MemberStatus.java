package com.devconnect.model;

/**
 * The state of a developer's membership in a project.
 *
 * Only ACTIVE members count towards a project's team size and a developer's
 * active project count. The other values are used once joining/applying
 * to projects is implemented (see POST /projects/{id}/apply).
 */
public enum MemberStatus {
    ACTIVE,
    INVITED,
    PENDING,
    LEFT
}
