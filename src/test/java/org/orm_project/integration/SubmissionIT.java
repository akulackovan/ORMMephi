package org.orm_project.integration;

import org.junit.jupiter.api.Test;
import org.orm_project.dto.request.*;
import org.orm_project.dto.response.*;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

public class SubmissionIT extends BaseIntegrationTest {

    @Test
    void shouldSubmitAndGradeAssignment() throws Exception {
        CourseResponse course = postJson("/api/courses",
                new CourseRequest("Основы Java", "Описание курса", 20, LocalDate.now(), category.id(), teacher.id()),
                201, CourseResponse.class);
        ModuleResponse module = postJson("/api/courses/modules",
                new ModuleRequest(course.id(), "Модуль 1", 1, "Введение"),
                201, ModuleResponse.class);
        LessonResponse lesson = postJson("/api/courses/modules/lessons",
                new LessonRequest(module.id(), "Урок 1", "Контент", null),
                201, LessonResponse.class);
        postJson("/api/enrollments",
                new EnrollmentRequest(student.id(), course.id()),
                201, EnrollmentResponse.class);

        AssignmentResponse assignment = postJson("/api/assignments",
                new AssignmentRequest(lesson.id(), teacher.id(), "ДЗ 1", "Реализовать REST API", LocalDate.now().plusDays(5), 100),
                201, AssignmentResponse.class);

        SubmissionResponse submission = postJson("/api/submissions",
                new SubmissionRequest(assignment.id(), student.id(), "https://github.com"),
                201, SubmissionResponse.class);
        assertNull(submission.score());

        postJson("/api/submissions",
                new SubmissionRequest(assignment.id(), student.id(), "https://github.com"),
                409, Void.class);

        patchJson("/api/submissions/" + submission.id() + "/grade",
                new GradeSubmissionRequest(student.id(), 100, "Сам себе"),
                400, Void.class);

        patchJson("/api/submissions/" + submission.id() + "/grade",
                new GradeSubmissionRequest(teacher.id(), 150, "Слишком много"),
                400, Void.class);

        patchJson("/api/submissions/" + submission.id() + "/grade",
                new GradeSubmissionRequest(teacher1.id(), 95, "Отличная работа!"),
                400, Void.class);

        SubmissionResponse graded = patchJson("/api/submissions/" + submission.id() + "/grade",
                new GradeSubmissionRequest(teacher.id(), 95, "Отличная работа!"),
                200, SubmissionResponse.class);
        assertEquals(95, graded.score());
        assertEquals("Отличная работа!", graded.feedback());

        SubmissionResponse fetched = getJson("/api/submissions/" + submission.id(), 200, SubmissionResponse.class);
        assertEquals(95, fetched.score());

        StudentStatsResponse stats = getJson("/api/users/" + student.id() + "/stats", 200, StudentStatsResponse.class);
        assertEquals(student.id(), stats.studentId());
        assertEquals(1, stats.activeCoursesCount());
        assertEquals(95.0, stats.averageAssignmentScore());
    }


    @Test
    void shouldForbidSubmissionIfNotEnrolledOrDeadlinePassed() throws Exception {
        CourseResponse course = postJson("/api/courses",
                new CourseRequest("Основы Java", "Описание", 20, LocalDate.now(), category.id(), teacher.id()),
                201, CourseResponse.class);
        ModuleResponse module = postJson("/api/courses/modules",
                new ModuleRequest(course.id(), "Модуль 1", 1, "Введение"),
                201, ModuleResponse.class);
        LessonResponse lesson = postJson("/api/courses/modules/lessons",
                new LessonRequest(module.id(), "Урок 1", "Контент", null),
                201, LessonResponse.class);

        AssignmentResponse futureHw = postJson("/api/assignments",
                new AssignmentRequest(lesson.id(), teacher.id(), "ДЗ Актуальное", "Задача", LocalDate.now().plusDays(3), 100),
                201, AssignmentResponse.class);

        postJson("/api/submissions",
                new SubmissionRequest(futureHw.id(), student.id(), "Решение без записи"),
                400, Void.class);

        postJson("/api/enrollments",
                new EnrollmentRequest(student.id(), course.id()),
                201, EnrollmentResponse.class);
        AssignmentResponse expiredHw = postJson("/api/assignments",
                new AssignmentRequest(lesson.id(), teacher.id(), "ДЗ Просроченное", "Задача", LocalDate.now().minusDays(1), 100),
                201, AssignmentResponse.class);

        postJson("/api/submissions",
                new SubmissionRequest(expiredHw.id(), student.id(), "Позднее решение"),
                400, Void.class);
    }
}
