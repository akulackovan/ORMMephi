package org.orm_project.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDate;

public record AssignmentRequest(
        @NotNull(message = "Lesson id is required")
        @Positive(message = "Lesson id must be positive")
        Long lessonId,

        @NotNull(message = "Teacher id is required")
        @Positive(message = "Teacher id must be positive")
        Long teacherId,

        @NotBlank(message = "Title must not be blank")
        String title,

        String description,

        LocalDate dueDate,

        @NotNull(message = "Max score is required")
        @Positive(message = "Max score must be greater than 0")
        Integer maxScore
) {
}