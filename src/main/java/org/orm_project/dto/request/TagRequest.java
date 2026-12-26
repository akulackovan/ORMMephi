package org.orm_project.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TagRequest(
        @NotBlank(message = "Tag name must not be blank")
        @Size(max = 100, message = "Tag name must not exceed 100 characters")
        String name
) {
}