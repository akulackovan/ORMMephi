package org.orm_project.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.List;

public record QuizSubmissionRequest(
        @NotNull(message = "Quiz id is required")
        @Positive(message = "Quiz id must be positive")
        Long quizId,

        @NotNull(message = "Student id is required")
        @Positive(message = "Student id must be positive")
        Long studentId,

        @NotEmpty(message = "Answers list must not be empty")
        List<@Valid QuestionAnswerRequest> answers
) {
}