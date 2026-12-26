package org.orm_project.dto.response;

import java.time.LocalDate;

public record AssignmentResponse(
        Long id,
        String title,
        String description,
        LocalDate dueDate,
        Integer maxScore
) {
}
