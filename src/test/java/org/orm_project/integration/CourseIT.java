package org.orm_project.integration;

import org.junit.jupiter.api.Test;
import org.orm_project.dto.request.*;
import org.orm_project.dto.response.*;
import org.orm_project.entity.enums.Role;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class CourseIT extends BaseIntegrationTest {

    @Test
    void shouldCreateReadUpdateAndDeleteCourse() throws Exception {
        CourseResponse created = postJson("/api/courses",
                new CourseRequest("Основы Spring ORM", "Базовый курс", 30, LocalDate.now(), category.id(), teacher.id()),
                201, CourseResponse.class);
        assertNotNull(created.id());

        CourseResponse fetched = getJson("/api/courses/" + created.id(), 200, CourseResponse.class);
        assertEquals("Основы Spring ORM", fetched.title());

        CourseResponse updated = putJson("/api/courses/" + created.id(),
                new CourseRequest("Spring ORM Продвинутый", "Новое описание", 45, LocalDate.now(), category.id(), teacher.id()),
                200, CourseResponse.class);
        assertEquals("Spring ORM Продвинутый", updated.title());

        deleteUrl("/api/courses/" + created.id(), 204);
        getJson("/api/courses/" + created.id(), 404, Void.class);
    }

    @Test
    void shouldForbidStudentFromCreatingCourse() throws Exception {
        postJson("/api/courses",
                new CourseRequest("Нелегальный курс", "Описание", 10, LocalDate.now(), category.id(), student.id()),
                400, Void.class);
    }

    @Test
    void shouldAddModuleAndLessonToCourse() throws Exception {
        CourseResponse course = postJson("/api/courses",
                new CourseRequest("Основы Java", "Описание курса", 20, LocalDate.now(), category.id(), teacher.id()),
                201, CourseResponse.class);

        ModuleResponse createdModule = postJson("/api/courses/modules",
                new ModuleRequest(course.id(), "Модуль 1: Введение", 1, "Вводный модуль"),
                201, ModuleResponse.class);
        assertNotNull(createdModule.id());
        assertEquals("Модуль 1: Введение", createdModule.title());

        CourseInfoResponse courseInfo = getJson("/api/courses/" + course.id() + "/modules", 200, CourseInfoResponse.class);
        assertEquals(1, courseInfo.modules().size());
        assertEquals(createdModule.id(), courseInfo.modules().get(0).id());

        LessonResponse createdLesson = postJson("/api/courses/modules/lessons",
                new LessonRequest(createdModule.id(), "Урок 1: Переменные", "Текст урока", "https://example.com"),
                201, LessonResponse.class);
        assertNotNull(createdLesson.id());
        assertEquals("Урок 1: Переменные", createdLesson.title());

        LessonResponse[] lessons = getJson("/api/courses/modules/" + createdModule.id() + "/lessons", 200, LessonResponse[].class);
        assertEquals(1, lessons.length);
        assertEquals(createdLesson.id(), lessons[0].id());

        deleteUrl("/api/courses/" + course.id(), 204);
        getJson("/api/courses/" + course.id(), 404, Void.class);
    }

    @Test
    void shouldAddMultipleModulesAndLessonsToCourse() throws Exception {
        CourseResponse course = postJson("/api/courses",
                new CourseRequest("Основы Java", "Описание", 20, LocalDate.now(), category.id(), teacher.id()),
                201, CourseResponse.class);

        ModuleResponse module1 = postJson("/api/courses/modules",
                new ModuleRequest(course.id(), "Модуль 1", 1, "Введение"),
                201, ModuleResponse.class);
        postJson("/api/courses/modules",
                new ModuleRequest(course.id(), "Модуль 2", 2, "ООП"),
                201, ModuleResponse.class);

        postJson("/api/courses/modules/lessons",
                new LessonRequest(module1.id(), "Урок 1.1", "Текст 1", null),
                201, LessonResponse.class);
        postJson("/api/courses/modules/lessons",
                new LessonRequest(module1.id(), "Урок 1.2", "Текст 2", null),
                201, LessonResponse.class);

        CourseInfoResponse courseInfo = getJson("/api/courses/" + course.id() + "/modules", 200, CourseInfoResponse.class);
        assertEquals(2, courseInfo.modules().size());

        LessonResponse[] lessons = getJson("/api/courses/modules/" + module1.id() + "/lessons", 200, LessonResponse[].class);
        assertEquals(2, lessons.length);
    }

    @Test
    void shouldUpdateCourseIncludingTeacherAndCascadeDelete() throws Exception {
        CourseResponse created = postJson("/api/courses",
                new CourseRequest("Основы Java", "Старое описание", 20, LocalDate.now(), category.id(), teacher.id()),
                201, CourseResponse.class);

        ModuleResponse module = postJson("/api/courses/modules",
                new ModuleRequest(created.id(), "Модуль 1", 1, "Введение"),
                201, ModuleResponse.class);
        postJson("/api/courses/modules/lessons",
                new LessonRequest(module.id(), "Урок 1", "Контент", null),
                201, LessonResponse.class);
        postJson("/api/enrollments",
                new EnrollmentRequest(student.id(), created.id()),
                201, EnrollmentResponse.class);

        CourseResponse updated = putJson("/api/courses/" + created.id(),
                new CourseRequest("Java Профессионал", "Новое описание", 35, LocalDate.now(), category.id(), teacher1.id()),
                200, CourseResponse.class);
        assertEquals("Java Профессионал", updated.title());
        assertEquals("Новое описание", updated.description());
        assertEquals(teacher1.name(), updated.teacherName());

        deleteUrl("/api/courses/" + created.id(), 204);

        getJson("/api/courses/" + created.id(), 404, Void.class);
        assertTrue(moduleRepository.findAll().isEmpty());
        assertTrue(lessonRepository.findAll().isEmpty());
        assertTrue(enrollmentRepository.findAll().isEmpty());
    }

    @Test
    void shouldAttachTagToCourseWithoutCascadeDeletingTag() throws Exception {
        CourseResponse course = postJson("/api/courses",
                new CourseRequest("Java Core", "Описание", 20, LocalDate.now(), category.id(), teacher.id()),
                201, CourseResponse.class);
        TagResponse tag = postJson("/api/tags",
                new TagRequest("Hibernate"), 201, TagResponse.class);

        postJson("/api/tags/" + course.id() + "/course/" + tag.id(), null, 204, Void.class);

        deleteUrl("/api/courses/" + course.id(), 204);
        TagResponse existingTag = getJson("/api/tags/" + tag.id(), 200, TagResponse.class);
        assertEquals("Hibernate", existingTag.name());
    }

}
