package org.orm_project.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;


public record ProfileRequest(
        @NotNull(message = "User id is required")
        @Positive(message = "User id must be positive")
        Long userId,

        @Size(max = 512, message = "Bio must not exceed 512 characters")
        String bio,

        @Size(max = 512, message = "Avatar URL must not exceed 512 characters")
        String avatarUrl
) {
}