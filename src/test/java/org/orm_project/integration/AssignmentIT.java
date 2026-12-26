package org.orm_project.integration;

import org.junit.jupiter.api.Test;
import org.orm_project.dto.request.*;
import org.orm_project.dto.response.*;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

public class AssignmentIT extends BaseIntegrationTest {

    @Test
    void shouldCreateReadUpdateAndDeleteAssignment() throws Exception {
        CourseResponse course = postJson("/api/courses",
                new CourseRequest("Основы Java", "Описание курса", 20, LocalDate.now(), category.id(), teacher.id()),
                201, CourseResponse.class);
        ModuleResponse module = postJson("/api/courses/modules",
                new ModuleRequest(course.id(), "Модуль 1", 1, "Введение"),
                201, ModuleResponse.class);
        LessonResponse lesson = postJson("/api/courses/modules/lessons",
                new LessonRequest(module.id(), "Урок 1", "Контент", null),
                201, LessonResponse.class);

        AssignmentResponse created = postJson("/api/assignments",
                new AssignmentRequest(lesson.id(), teacher.id(), "ДЗ 1", "Описание", LocalDate.now().plusDays(5), 100),
                201, AssignmentResponse.class);
        assertNotNull(created.id());

        AssignmentResponse[] lessonAssignments = getJson(
                "/api/assignments/lesson/" + lesson.id(), 200, AssignmentResponse[].class);
        assertEquals(1, lessonAssignments.length);

        AssignmentResponse updated = putJson("/api/assignments/" + created.id(),
                new AssignmentRequest(lesson.id(), teacher.id(), "ДЗ 1 (обновлено)", "Новое описание", LocalDate.now().plusDays(7), 120),
                200, AssignmentResponse.class);
        assertEquals("ДЗ 1 (обновлено)", updated.title());
        assertEquals(120, updated.maxScore());

        deleteUrl("/api/assignments/" + created.id() + "?teacherId=" + teacher.id(), 204);
        AssignmentResponse[] afterDelete = getJson(
                "/api/assignments/lesson/" + lesson.id(), 200, AssignmentResponse[].class);
        assertEquals(0, afterDelete.length);
    }

    @Test
    void shouldForbidStudentFromCreatingAssignment() throws Exception {
        CourseResponse course = postJson("/api/courses",
                new CourseRequest("Основы Java", "Описание", 20, LocalDate.now(), category.id(), teacher.id()),
                201, CourseResponse.class);
        ModuleResponse module = postJson("/api/courses/modules",
                new ModuleRequest(course.id(), "Модуль 1", 1, "Введение"),
                201, ModuleResponse.class);
        LessonResponse lesson = postJson("/api/courses/modules/lessons",
                new LessonRequest(module.id(), "Урок 1", "Контент", null),
                201, LessonResponse.class);

        postJson("/api/assignments",
                new AssignmentRequest(lesson.id(), student.id(), "Чужое ДЗ", "Описание", LocalDate.now().plusDays(3), 100),
                400, Void.class);
    }
}
