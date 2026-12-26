package org.orm_project.dto.response;

public record LessonResponse(
        Long id,
        ModuleResponse module,
        String title,
        String content,
        String videoUrl
) {
}