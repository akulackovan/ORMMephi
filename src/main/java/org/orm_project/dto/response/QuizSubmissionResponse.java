package org.orm_project.dto.response;

import java.time.LocalDateTime;

public record QuizSubmissionResponse(
        Long id,
        QuizSummaryResponse quiz,
        UserResponse user,
        Integer score,
        LocalDateTime takenAt
) {
}