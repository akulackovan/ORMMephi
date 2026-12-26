package org.orm_project.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.orm_project.dto.request.AnswerOptionRequest;
import org.orm_project.dto.request.QuestionRequest;
import org.orm_project.dto.request.QuizRequest;
import org.orm_project.dto.request.QuizSubmissionRequest;
import org.orm_project.dto.response.AnswerOptionResponse;
import org.orm_project.dto.response.QuestionResponse;
import org.orm_project.dto.response.QuizResponse;
import org.orm_project.dto.response.QuizSubmissionResponse;
import org.orm_project.service.AnswerOptionService;
import org.orm_project.service.QuestionService;
import org.orm_project.service.QuizService;
import org.orm_project.service.QuizSubmissionService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/quizzes")
@RequiredArgsConstructor
@Tag(name = "Тесты (Квизы)", description = "Создание тестов, вопросов, вариантов ответов и прохождение тестирования")
public class QuizController {

    private final QuizService quizService;
    private final QuestionService questionService;
    private final AnswerOptionService answerOptionService;
    private final QuizSubmissionService quizSubmissionService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Создать тест", description = "Создает тест и привязывает его к модулю курса")
    public QuizResponse createQuiz(@Valid @RequestBody QuizRequest request) {
        return quizService.createQuiz(request);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Получить тест по ID", description = "Возвращает тест со списком вопросов и вариантов ответов")
    public QuizResponse getQuizById(@PathVariable Long id) {
        return quizService.getQuizById(id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Обновить тест", description = "Обновить тест")
    public QuizResponse updateQuiz(@PathVariable Long id, @Valid @RequestBody QuizRequest request) {
        return quizService.updateQuiz(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Удалить тест", description = "Удаляет тест и все его вопросы с вариантами ответов")
    public void deleteQuiz(@PathVariable Long id) {
        quizService.deleteQuiz(id);
    }

    @GetMapping("/module/{moduleId}")
    @Operation(summary = "Получить тест модуля", description = "Возвращает тест, привязанный к указанному модулю")
    public QuizResponse getQuizByModuleId(@PathVariable Long moduleId) {
        return quizService.getQuizByModuleId(moduleId);
    }

    @PostMapping("/submit")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Отправить ответы на тест", description = "Проверяет ответы студента, подсчитывает баллы и сохраняет результат")
    public QuizSubmissionResponse submitQuiz(@Valid @RequestBody QuizSubmissionRequest request) {
        return quizSubmissionService.submitQuiz(request);
    }

    @GetMapping("/{quizId}/submissions")
    @Operation(summary = "Результаты по тесту", description = "Возвращает все попытки прохождения указанного теста")
    public List<QuizSubmissionResponse> getSubmissionsByQuiz(@PathVariable Long quizId) {
        return quizSubmissionService.getSubmissionsByQuiz(quizId);
    }

    @GetMapping("/submissions/student/{studentId}")
    @Operation(summary = "Результаты тестов студента", description = "Возвращает все пройденные студентом тесты и набранные баллы")
    public List<QuizSubmissionResponse> getSubmissionsByStudent(@PathVariable Long studentId) {
        return quizSubmissionService.getSubmissionsByStudent(studentId);
    }

    @PostMapping("/questions")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Добавить вопрос в тест", description = "Создает новый вопрос (SINGLE_CHOICE или MULTIPLE_CHOICE) для теста")
    public QuestionResponse createQuestion(@Valid @RequestBody QuestionRequest request) {
        return questionService.createQuestion(request);
    }

    @PutMapping("/questions/{id}")
    @Operation(summary = "Обновить вопрос", description = "Обновить вопрос")
    public QuestionResponse updateQuestion(@PathVariable Long id, @Valid @RequestBody QuestionRequest request) {
        return questionService.updateQuestion(id, request);
    }

    @GetMapping("/questions/{id}")
    @Operation(summary = "Получить вопрос по ID")
    public QuestionResponse getQuestionById(@PathVariable Long id) {
        return questionService.getQuestionById(id);
    }

    @DeleteMapping("/questions/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Удалить вопрос")
    public void deleteQuestion(@PathVariable Long id) {
        questionService.deleteQuestion(id);
    }

    @PostMapping("/options")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Добавить вариант ответа", description = "Добавляет вариант ответа к вопросу с флагом правильности")
    public AnswerOptionResponse createAnswerOption(@Valid @RequestBody AnswerOptionRequest request) {
        return answerOptionService.createAnswerOption(request);
    }

    @GetMapping("/options/{id}")
    @Operation(summary = "Получить вариант ответа по ID", description = "Получить вариант ответа по ID")
    public AnswerOptionResponse getAnswerOptionById(@PathVariable Long id) {
        return answerOptionService.getAnswerOptionById(id);
    }

    @PutMapping("/options/{id}")
    @Operation(summary = "Обновить вариант ответа")
    public AnswerOptionResponse updateAnswerOption(@PathVariable Long id, @Valid @RequestBody AnswerOptionRequest request) {
        return answerOptionService.updateAnswerOption(id, request);
    }

    @DeleteMapping("/options/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Удалить вариант ответа")
    public void deleteAnswerOption(@PathVariable Long id) {
        answerOptionService.deleteAnswerOption(id);
    }

}
