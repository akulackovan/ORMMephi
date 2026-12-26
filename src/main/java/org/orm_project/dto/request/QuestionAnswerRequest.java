package org.orm_project.dto.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.List;

public record QuestionAnswerRequest(
        @NotNull(message = "Question id is required")
        @Positive(message = "Question id must be positive")
        Long questionId,

        @NotEmpty(message = "At least one answer option must be selected")
        List<@NotNull(message = "Answer option id must not be null")
        @Positive(message = "Answer option id must be positive") Long> answerOptionIds
) {
}