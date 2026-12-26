package org.orm_project.dto.response;

import java.time.LocalDate;

public record EnrollmentResponse(
        Long id,
        UserResponse user,
        CourseResponse course,
        LocalDate enrollDate,
        String status
) {
}