package org.orm_project.dto.response;

public record AnswerOptionResponse(
        Long id,
        String text,
        Boolean isCorrect
) {
}