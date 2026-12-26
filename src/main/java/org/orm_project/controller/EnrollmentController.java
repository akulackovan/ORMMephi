package org.orm_project.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.orm_project.dto.request.EnrollmentRequest;
import org.orm_project.dto.response.EnrollmentResponse;
import org.orm_project.service.EnrollmentService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/enrollments")
@RequiredArgsConstructor
@Tag(name = "Записи на курс", description = "Управление записями на курсы")
public class EnrollmentController {

    private final EnrollmentService enrollmentService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Запись на курс", description = "Записать студента на курс")
    public EnrollmentResponse enrollStudent(@Valid @RequestBody EnrollmentRequest request) {
        return enrollmentService.enrollStudent(request.userId(), request.courseId());
    }

    @GetMapping("/student/{userId}")
    @Operation(summary = "Получить курсы студента", description = "Получить список всех записей студента на курсы")
    public List<EnrollmentResponse> getStudentEnrollments(@PathVariable Long userId) {
        return enrollmentService.getStudentEnrollments(userId);
    }

    @PutMapping("/cancel")
    @Operation(summary = "Отменить запись", description = "Отменить запись студента на курс")
    public EnrollmentResponse cancelEnrollment(@Valid @RequestBody EnrollmentRequest request) {
        return enrollmentService.cancelEnrollment(request.userId(), request.courseId());
    }

    @GetMapping("/course/{courseId}")
    @Operation(summary = "Получить студентов курса", description = "Возвращает список всех записей студентов на указанный курс")
    public List<EnrollmentResponse> getCourseEnrollments(@PathVariable Long courseId) {
        return enrollmentService.getCourseEnrollments(courseId);
    }

}
