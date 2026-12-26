package org.orm_project.integration;

import org.junit.jupiter.api.Test;
import org.orm_project.dto.request.*;
import org.orm_project.dto.response.*;
import org.orm_project.entity.enums.Role;

import static org.junit.jupiter.api.Assertions.*;

public class UserIT extends BaseIntegrationTest {

    @Test
    void shouldCreateReadUpdateAndDeleteUser() throws Exception {
        UserResponse created = postJson("/api/users",
                new UserRequest("Пользователь", "mail@test.com", Role.STUDENT, "", ""), 201, UserResponse.class);
        assertNotNull(created.id());

        UserResponse fetched = getJson("/api/users/" + created.id(), 200, UserResponse.class);
        assertEquals(created.id(), fetched.id());
        assertEquals(created.name(), fetched.name());
        assertEquals(created.email(), fetched.email());
        assertEquals(created.role(), fetched.role());

        putJson("/api/users/" + created.id(),
                new UserRequest("Тестовый пользователь", "mail@test.com", Role.STUDENT, "", ""), 200,
                UserResponse.class);
        fetched = getJson("/api/users/" + created.id(), 200, UserResponse.class);
        assertEquals(created.id(), fetched.id());
        assertEquals("Тестовый пользователь", fetched.name());
        assertEquals(created.email(), fetched.email());
        assertEquals(created.role(), fetched.role());

        deleteUrl("/api/users/" + created.id(), 204);
        getJson("/api/users/" + created.id(), 404, Void.class);
    }

    @Test
    void validateUser() throws Exception {
        postJson("/api/users", new UserRequest("Пользователь", "mailtest.com", Role.STUDENT, "", ""), 400, Void.class);

        postJson("/api/users", new UserRequest("а".repeat(101), "mail@test.com", Role.STUDENT, "", ""), 400,
                Void.class);

        postJson("/api/users", new UserRequest("Пользователь", teacher.email(), Role.STUDENT, "", ""), 409, Void.class);
    }

    @Test
    void shouldReturnStudentStats() throws Exception {
        StudentStatsResponse stats = getJson("/api/users/" + student.id() + "/stats", 200, StudentStatsResponse.class);
        assertEquals(student.id(), stats.studentId());
        assertEquals(0, stats.activeCoursesCount());
        assertEquals(0.0, stats.averageAssignmentScore());

        getJson("/api/users/" + teacher.id() + "/stats", 400, Void.class);

    }

    @Test
    void shouldCascadeDeleteStudentRecordsWithoutAffectingCourseAndForbidDeletingTeacherWithCourses() throws Exception {
        CourseResponse course = postJson("/api/courses",
                new CourseRequest("Основы Java", "Описание", 20, java.time.LocalDate.now(), category.id(),
                        teacher.id()), 201, CourseResponse.class);
        ModuleResponse module = postJson("/api/courses/modules",
                new ModuleRequest(course.id(), "Модуль 1", 1, "Введение"), 201, ModuleResponse.class);
        LessonResponse lesson = postJson("/api/courses/modules/lessons",
                new LessonRequest(module.id(), "Урок 1", "Контент", null), 201, LessonResponse.class);
        postJson("/api/enrollments", new EnrollmentRequest(student.id(), course.id()), 201, EnrollmentResponse.class);
        AssignmentResponse hw = postJson("/api/assignments",
                new AssignmentRequest(lesson.id(), teacher.id(), "ДЗ 1", "Задача",
                        java.time.LocalDate.now().plusDays(3), 100), 201, AssignmentResponse.class);
        postJson("/api/submissions", new SubmissionRequest(hw.id(), student.id(), "Решение студента"), 201,
                SubmissionResponse.class);

        deleteUrl("/api/users/" + teacher.id(), 400);

        deleteUrl("/api/users/" + student.id(), 204);

        getJson("/api/users/" + student.id(), 404, Void.class);
        assertTrue(enrollmentRepository.findAll().isEmpty());
        assertTrue(submissionRepository.findAll().isEmpty());
        assertNotNull(getJson("/api/courses/" + course.id(), 200, CourseResponse.class));

        putJson("/api/courses/" + course.id(),
                new CourseRequest("Основы Java", "Описание", 20, java.time.LocalDate.now(), category.id(),
                        teacher1.id()), 200, CourseResponse.class);
        deleteUrl("/api/users/" + teacher.id(), 204);
        deleteUrl("/api/users/" + teacher1.id(), 400);

    }


}
