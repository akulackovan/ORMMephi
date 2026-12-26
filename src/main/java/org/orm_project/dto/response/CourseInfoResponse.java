package org.orm_project.dto.response;

import java.util.List;

public record CourseInfoResponse(
        CourseResponse course,
        List<ModuleResponse> modules
) {
}
