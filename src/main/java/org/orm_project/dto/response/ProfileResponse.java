package org.orm_project.dto.response;

public record ProfileResponse(
        Long id,
        UserResponse user,
        String bio,
        String avatarUrl
) {
}