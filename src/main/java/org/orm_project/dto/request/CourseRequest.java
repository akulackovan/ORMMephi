package org.orm_project.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDate;

public record CourseRequest(
        @NotBlank(message = "Course title must not be blank")
        String title,

        String description,

        @Positive(message = "Duration must be positive")
        Integer duration,

        LocalDate startDate,

        @NotNull(message = "Category id is required")
        Long categoryId,

        @NotNull(message = "Teacher id is required")
        Long teacherId
) {
}