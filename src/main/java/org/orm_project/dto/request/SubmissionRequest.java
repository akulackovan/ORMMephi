package org.orm_project.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record SubmissionRequest(
        @NotNull(message = "Assignment id is required")
        @Positive(message = "Assignment id must be positive")
        Long assignmentId,

        @NotNull(message = "Student id is required")
        @Positive(message = "Student id must be positive")
        Long studentId,

        @NotBlank(message = "Submission content must not be blank")
        String content
) {
}