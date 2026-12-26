package org.orm_project.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record LessonRequest(
        @NotNull(message = "Module id is required")
        @Positive(message = "Module id must be positive")
        Long moduleId,

        @NotBlank(message = "Lesson title must not be blank")
        @Size(max = 150, message = "Lesson title must not exceed 150 characters")
        String title,

        @Size(max = 2000, message = "Content must not exceed 2000 characters")
        String content,

        @Size(max = 512, message = "Video URL must not exceed 512 characters")
        String videoUrl
) {
}