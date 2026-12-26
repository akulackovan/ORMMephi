package org.orm_project.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record GradeSubmissionRequest(

        @NotNull(message = "Teacher id is required")
        @Positive(message = "Teacher id must be positive")
        Long teacherId,

        @NotNull(message = "Score is required")
        @PositiveOrZero(message = "Score must be greater than or equal to 0")
        Integer score,

        @Size(max = 2000, message = "Feedback must not exceed 2000 characters")
        String feedback
) {
}