package org.orm_project.dto.response;

import java.time.LocalDateTime;

public record ErrorResponse(
        LocalDateTime time,
        int code,
        String error,
        String message
) {
    public ErrorResponse(int code, String error, String message) {
        this(LocalDateTime.now(), code, error, message);
    }
}
