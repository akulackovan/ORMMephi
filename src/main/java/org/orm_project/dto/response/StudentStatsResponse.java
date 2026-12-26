package org.orm_project.dto.response;

public record StudentStatsResponse(
        Long studentId,
        int activeCoursesCount,
        int gradedAssignmentsCount,
        double averageAssignmentScore,
        int passedQuizzesCount,
        double averageQuizScore
) {
}
