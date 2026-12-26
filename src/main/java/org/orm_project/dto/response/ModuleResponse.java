package org.orm_project.dto.response;

public record ModuleResponse(
        Long id,
        CourseResponse course,
        String title,
        Integer orderIndex,
        String description
) {
}