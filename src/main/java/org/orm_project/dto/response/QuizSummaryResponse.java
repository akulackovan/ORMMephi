package org.orm_project.dto.response;

public record QuizSummaryResponse(
        Long id,
        String title,
        Integer timeLimit
) {
}