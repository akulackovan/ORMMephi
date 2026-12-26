package org.orm_project.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.orm_project.dto.request.GradeSubmissionRequest;
import org.orm_project.dto.request.SubmissionRequest;
import org.orm_project.dto.response.SubmissionResponse;
import org.orm_project.service.SubmissionService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/submissions")
@RequiredArgsConstructor
@Tag(name = "Решения домашних заданий", description = "Отправка решений студентами и выставление оценок преподавателями")
public class SubmissionController {

    private final SubmissionService submissionService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Отправить решение", description = "Отправка студентом ответа на домашнее задание")
    public SubmissionResponse submitAssignment(@Valid @RequestBody SubmissionRequest request) {
        return submissionService.submitAssignment(request);
    }

    @PatchMapping("/{submissionId}/grade")
    @Operation(summary = "Оценить решение", description = "Выставление преподавателем балла и комментария")
    public SubmissionResponse gradeSubmission(
            @PathVariable Long submissionId,
            @Valid @RequestBody GradeSubmissionRequest request
    ) {
        return submissionService.gradeSubmission(submissionId, request);
    }

    @GetMapping("/assignment/{assignmentId}")
    @Operation(summary = "Решения по заданию", description = "Возвращает все решения по конкретному заданию")
    public List<SubmissionResponse> getSubmissionsByAssignment(@PathVariable Long assignmentId) {
        return submissionService.getSubmissionsByAssignment(assignmentId);
    }

    @GetMapping("/student/{studentId}")
    @Operation(summary = "Решения студента", description = "Возвращает все сданные домашние задания студента")
    public List<SubmissionResponse> getSubmissionsByStudent(@PathVariable Long studentId) {
        return submissionService.getSubmissionsByStudent(studentId);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Получить решение по ID", description = "Возвращает конкретное решение студента и выставленную оценку")
    public SubmissionResponse getSubmissionById(@PathVariable Long id) {
        return submissionService.getSubmissionById(id);
    }

}
