package org.orm_project.dto.response;

import java.time.LocalDateTime;

public record CourseReviewResponse(
        Long id,
        Long courseId,
        Long studentId,
        Integer rating,
        String comment,
        LocalDateTime createdAt
) {
}