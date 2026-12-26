package org.orm_project.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record QuizRequest(
        @NotNull(message = "Module id is required")
        @Positive(message = "Module id must be positive")
        Long moduleId,

        @NotBlank(message = "Quiz title must not be blank")
        @Size(max = 150, message = "Quiz title must not exceed 150 characters")
        String title,

        @Positive(message = "Time limit must be positive")
        Integer timeLimit
) {
}