package org.orm_project.integration;

import org.hibernate.LazyInitializationException;
import org.junit.jupiter.api.Test;
import org.orm_project.dto.request.CourseRequest;
import org.orm_project.dto.request.LessonRequest;
import org.orm_project.dto.request.ModuleRequest;
import org.orm_project.dto.response.CourseResponse;
import org.orm_project.dto.response.ModuleResponse;
import org.orm_project.entity.Course;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

public class LazyLoadingIT extends BaseIntegrationTest {

    @Autowired
    private TransactionTemplate transactionTemplate;

    @Test
    void shouldThrowLazyInitializationExceptionOutsideTransaction() throws Exception {
        CourseResponse created = postJson("/api/courses",
                new CourseRequest("Ленивая загрузка Hibernate", "Описание", 20, LocalDate.now(), category.id(), teacher.id()),
                201, CourseResponse.class);
        ModuleResponse module = postJson("/api/courses/modules",
                new ModuleRequest(created.id(), "Модуль 1", 1, "Введение"),
                201, ModuleResponse.class);
        postJson("/api/courses/modules/lessons",
                new LessonRequest(module.id(), "Урок 1", "Контент", null),
                201, Object.class);

        Course detachedCourse = transactionTemplate.execute(status ->
                courseRepository.findById(created.id()).orElseThrow()
        );

        assertNotNull(detachedCourse);
        assertThrows(LazyInitializationException.class, () -> detachedCourse.getModules().size());
    }

    @Test
    void shouldLoadModulesWithoutExceptionUsingJoinFetchAndTransaction() throws Exception {
        CourseResponse created = postJson("/api/courses",
                new CourseRequest("Жадная загрузка Hibernate", "Описание", 20, LocalDate.now(), category.id(), teacher.id()),
                201, CourseResponse.class);
        postJson("/api/courses/modules",
                new ModuleRequest(created.id(), "Модуль 1", 1, "Введение"),
                201, ModuleResponse.class);

        Course initializedInTx = transactionTemplate.execute(status -> {
            Course c = courseRepository.findById(created.id()).orElseThrow();
            c.getModules().size();
            return c;
        });
        assertNotNull(initializedInTx);
        assertEquals(1, initializedInTx.getModules().size());

        Course fetchedWithJoin = courseRepository.findByIdWithModules(created.id()).orElseThrow();
        assertDoesNotThrow(() -> fetchedWithJoin.getModules().size());
        assertEquals(1, fetchedWithJoin.getModules().size());
    }
}
