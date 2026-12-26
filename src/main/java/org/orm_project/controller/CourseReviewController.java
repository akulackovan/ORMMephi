package org.orm_project.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.orm_project.dto.request.CourseReviewRequest;
import org.orm_project.dto.response.CourseReviewResponse;
import org.orm_project.service.CourseReviewService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reviews")
@RequiredArgsConstructor
@Tag(name = "Отзывы о курсах", description = "Управление оценками и отзывами студентов")
public class CourseReviewController {

    private final CourseReviewService reviewService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Оставить отзыв о курсе")
    public CourseReviewResponse createReview(@Valid @RequestBody CourseReviewRequest request) {
        return reviewService.createReview(request);
    }

    @GetMapping("/course/{courseId}")
    @Operation(summary = "Получить все отзывы курса")
    public List<CourseReviewResponse> getReviewsByCourse(@PathVariable Long courseId) {
        return reviewService.getReviewsByCourse(courseId);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Обновить отзыв")
    public CourseReviewResponse updateReview(@PathVariable Long id, @Valid @RequestBody CourseReviewRequest request) {
        return reviewService.updateReview(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Удалить отзыв")
    public void deleteReview(@PathVariable Long id) {
        reviewService.deleteReview(id);
    }
}
