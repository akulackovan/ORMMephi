package org.orm_project.dto.response;


import java.util.List;

public record QuizResponse(
        Long id,
        ModuleResponse module,
        String title,
        Integer timeLimit,
        List<QuestionResponse> questions,
        List<QuizSubmissionResponse> submissions
) {
}
