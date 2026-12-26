package org.orm_project.dto.response;

import java.time.LocalDate;
import java.util.List;

public record CourseResponse(
        Long id,
        String title,
        String description,
        Integer duration,
        LocalDate startDate,
        String categoryName,
        String teacherName,
        List<String> tags
) {
}
