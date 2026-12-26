package org.orm_project.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.orm_project.entity.enums.QuestionType;

public record QuestionRequest(
        @NotNull(message = "Quiz id is required")
        @Positive(message = "Quiz id must be positive")
        Long quizId,

        @NotBlank(message = "Question text must not be blank")
        @Size(max = 512, message = "Question text must not exceed 512 characters")
        String text,

        @NotNull(message = "Question type is required")
        QuestionType type
) {
}