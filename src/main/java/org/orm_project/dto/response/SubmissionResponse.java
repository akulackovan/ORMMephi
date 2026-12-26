package org.orm_project.dto.response;

import java.time.LocalDateTime;

public record SubmissionResponse(
        Long id,
        AssignmentResponse assignment,
        UserResponse student,
        LocalDateTime submittedAt,
        String content,
        Integer score,
        String feedback
) {
}