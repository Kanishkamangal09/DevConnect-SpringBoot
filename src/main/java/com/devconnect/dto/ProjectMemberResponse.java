package com.devconnect.dto;

import com.devconnect.model.MemberRole;
import com.devconnect.model.ProjectMember;

import java.time.LocalDateTime;

/**
 * What GET /api/v1/projects/{id}/members returns for each member.
 *
 * Why not return the ProjectMember entity directly?
 *  - Its "project" and "developer" fields are LAZY Hibernate placeholders (proxies)
 *    that Jackson can't turn into JSON.
 *  - We only want a few simple fields, not the whole Developer and Project.
 * A DTO (Data Transfer Object) is a plain class shaped exactly like the JSON we want.
 *
 * A Java "record" automatically gets a constructor, getters, equals and toString.
 */
public record ProjectMemberResponse(
        Long id,
        Long developerId,
        String developerName,
        MemberRole role,
        LocalDateTime joinedAt
) {
    /** Copies the fields we need out of a ProjectMember entity. */
    public static ProjectMemberResponse from(ProjectMember member) {
        return new ProjectMemberResponse(
                member.getId(),
                member.getDeveloper().getId(),
                member.getDeveloper().getName(),   // loads the developer (inside the transaction)
                member.getRole(),
                member.getJoinedAt()
        );
    }
}
