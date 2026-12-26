package org.orm_project.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.orm_project.dto.request.AssignmentRequest;
import org.orm_project.dto.response.AssignmentResponse;
import org.orm_project.service.AssignmentService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/assignments")
@RequiredArgsConstructor
@Tag(name = "Домашние задания и решения", description = "Создание заданий, отправка решений студентами и выставление оценок")
public class AssignmentController {

    private final AssignmentService assignmentService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Создать задание", description = "Создает практическое домашнее задание к уроку")
    public AssignmentResponse createAssignment(@Valid @RequestBody AssignmentRequest request) {
        return assignmentService.createAssignment(request);
    }

    @GetMapping("/lesson/{lessonId}")
    @Operation(summary = "Задания урока", description = "Возвращает список всех домашних заданий для указанного урока")
    public List<AssignmentResponse> getAssignmentsByLesson(@PathVariable Long lessonId) {
        return assignmentService.getAssignmentsByLesson(lessonId);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Обновить задание")
    public AssignmentResponse updateAssignment(@PathVariable Long id, @Valid @RequestBody AssignmentRequest request) {
        return assignmentService.updateAssignment(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Удалить задание", description = "Удаляет задание (доступно только преподавателю этого курса)")
    public void deleteAssignment(@PathVariable Long id, @RequestParam Long teacherId) {
        assignmentService.deleteAssignment(id, teacherId);
    }

}
