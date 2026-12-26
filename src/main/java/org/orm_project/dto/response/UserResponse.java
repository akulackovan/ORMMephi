package org.orm_project.dto.response;

public record UserResponse(
        Long id,
        String name,
        String email,
        String role
) {
}
