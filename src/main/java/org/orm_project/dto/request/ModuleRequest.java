package org.orm_project.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record ModuleRequest(
        @NotNull(message = "Course id is required")
        @Positive(message = "Course id must be positive")
        Long courseId,

        @NotBlank(message = "Module title must not be blank")
        @Size(max = 150, message = "Module title must not exceed 150 characters")
        String title,

        @NotNull(message = "Order index is required")
        @Positive(message = "Order index must be positive")
        Integer orderIndex,

        @Size(max = 2000, message = "Description must not exceed 2000 characters")
        String description
) {
}
