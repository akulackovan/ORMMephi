package org.orm_project.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record AnswerOptionRequest(
        @NotNull(message = "Question id is required")
        @Positive(message = "Question id must be positive")
        Long questionId,

        @NotBlank(message = "Answer text must not be blank")
        @Size(max = 512, message = "Answer text must not exceed 512 characters")
        String text,

        @NotNull(message = "isCorrect flag is required")
        Boolean isCorrect
) {
}