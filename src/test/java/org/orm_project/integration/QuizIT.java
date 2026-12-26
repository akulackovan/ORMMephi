package org.orm_project.integration;

import org.junit.jupiter.api.Test;
import org.orm_project.dto.request.*;
import org.orm_project.dto.response.*;
import org.orm_project.entity.enums.QuestionType;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class QuizIT extends BaseIntegrationTest {

    @Test
    void shouldCreateAndPassQuizWithScoreCalculation() throws Exception {
        CourseResponse course = postJson("/api/courses",
                new CourseRequest("Основы Spring Boot", "Описание", 20, LocalDate.now(), category.id(), teacher.id()),
                201, CourseResponse.class);
        ModuleResponse module = postJson("/api/courses/modules",
                new ModuleRequest(course.id(), "Модуль 1", 1, "Введение"),
                201, ModuleResponse.class);
        postJson("/api/enrollments",
                new EnrollmentRequest(student.id(), course.id()),
                201, EnrollmentResponse.class);

        QuizResponse quiz = postJson("/api/quizzes",
                new QuizRequest(module.id(), "Тест по модулю 1", 15),
                201, QuizResponse.class);
        assertNotNull(quiz.id());

        QuestionResponse q1 = postJson("/api/quizzes/questions",
                new QuestionRequest(quiz.id(), "2 + 2 = ?", QuestionType.SINGLE_CHOICE),
                201, QuestionResponse.class);
        AnswerOptionResponse q1Right = postJson("/api/quizzes/options",
                new AnswerOptionRequest(q1.id(), "4", true),
                201, AnswerOptionResponse.class);
        postJson("/api/quizzes/options",
                new AnswerOptionRequest(q1.id(), "5", false),
                201, AnswerOptionResponse.class);

        QuestionResponse q2 = postJson("/api/quizzes/questions",
                new QuestionRequest(quiz.id(), "Модификаторы доступа в Java", QuestionType.MULTIPLE_CHOICE),
                201, QuestionResponse.class);
        AnswerOptionResponse q2Right1 = postJson("/api/quizzes/options",
                new AnswerOptionRequest(q2.id(), "public", true),
                201, AnswerOptionResponse.class);
        AnswerOptionResponse q2Right2 = postJson("/api/quizzes/options",
                new AnswerOptionRequest(q2.id(), "private", true),
                201, AnswerOptionResponse.class);
        postJson("/api/quizzes/options",
                new AnswerOptionRequest(q2.id(), "static", false),
                201, AnswerOptionResponse.class);

        QuizSubmissionResponse result = postJson("/api/quizzes/submit",
                new QuizSubmissionRequest(quiz.id(), student.id(), List.of(
                        new QuestionAnswerRequest(q1.id(), List.of(q1Right.id())),
                        new QuestionAnswerRequest(q2.id(), List.of(q2Right1.id(), q2Right2.id()))
                )),
                201, QuizSubmissionResponse.class);

        assertEquals(2, result.score());

        StudentStatsResponse stats = getJson(
                "/api/users/" + student.id() + "/stats", 200, StudentStatsResponse.class);
        assertEquals(1, stats.passedQuizzesCount());
        assertEquals(2.0, stats.averageQuizScore());

        QuizSubmissionResponse[] results = getJson(
                "/api/quizzes/submissions/student/" + student.id(), 200, QuizSubmissionResponse[].class);
        assertEquals(1, results.length);
        assertEquals(2, results[0].score());
    }

    @Test
    void shouldForbidTakingQuizIfStudentNotEnrolled() throws Exception {
        CourseResponse course = postJson("/api/courses",
                new CourseRequest("Основы Spring Boot", "Описание", 20, LocalDate.now(), category.id(), teacher.id()),
                201, CourseResponse.class);
        ModuleResponse module = postJson("/api/courses/modules",
                new ModuleRequest(course.id(), "Модуль 1", 1, "Введение"),
                201, ModuleResponse.class);
        QuizResponse quiz = postJson("/api/quizzes",
                new QuizRequest(module.id(), "Тест 1", 10),
                201, QuizResponse.class);

        postJson("/api/quizzes/submit",
                new QuizSubmissionRequest(quiz.id(), student.id(), List.of()),
                400, Void.class);
    }
}
