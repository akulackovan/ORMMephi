package org.orm_project.dto.response;

import java.util.List;

public record QuestionResponse(
        Long id,
        String text,
        String type,
        List<AnswerOptionResponse> answerOptions
) {
}