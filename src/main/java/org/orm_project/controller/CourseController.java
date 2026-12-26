package org.orm_project.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.orm_project.dto.request.CourseRequest;
import org.orm_project.dto.request.LessonRequest;
import org.orm_project.dto.request.ModuleRequest;
import org.orm_project.dto.response.CourseInfoResponse;
import org.orm_project.dto.response.CourseResponse;
import org.orm_project.dto.response.LessonResponse;
import org.orm_project.dto.response.ModuleResponse;
import org.orm_project.service.CourseService;
import org.orm_project.service.LessonService;
import org.orm_project.service.ModuleService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/courses")
@RequiredArgsConstructor
@Tag(name = "Курсы, модули и уроки", description = "Управление курсами и их учебной структурой")
public class CourseController {
    private final CourseService courseService;
    private final ModuleService moduleService;
    private final LessonService lessonService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Создать курс", description = "Создает новый учебный курс (доступно только пользователям с ролью TEACHER)")
    public CourseResponse createCourse(@Valid @RequestBody CourseRequest request) {
        return courseService.createCourse(request);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Получить курс по ID", description = "Возвращает основную информацию о курсе")
    public CourseResponse getCourseById(@PathVariable Long id) {
        return courseService.getCourseById(id);
    }

    @GetMapping
    @Operation(summary = "Получить все курсы", description = "Возвращает список всех доступных курсов")
    public List<CourseResponse> getAllCourses() {
        return courseService.getAllCourses();
    }

    @PutMapping("/{id}")
    @Operation(summary = "Обновить курс", description = "Обновляет информацию о курсе, категорию или преподавателя")
    public CourseResponse updateCourse(@PathVariable Long id, @Valid @RequestBody CourseRequest request) {
        return courseService.updateCourse(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Удалить курс", description = "Удаляет курс и каскадно связанные с ним модули, уроки и записи")
    public void deleteCourse(@PathVariable Long id) {
        courseService.deleteCourse(id);
    }

    @GetMapping("/category/{id}")
    @Operation(summary = "Курсы по категории", description = "Возвращает список курсов указанной категории")
    public List<CourseResponse> getCoursesByCategory(@PathVariable Long id) {
        return courseService.getCoursesByCategoryId(id);
    }

    @GetMapping("/teacher/{id}")
    @Operation(summary = "Курсы преподавателя", description = "Возвращает список курсов, созданных преподавателем")
    public List<CourseResponse> getCoursesByTeacher(@PathVariable Long id) {
        return courseService.getCoursesByTeacherId(id);
    }

    @GetMapping("/{courseId}/modules")
    @Operation(summary = "Курс со списком модулей", description = "Возвращает подробную информацию о курсе вместе с его модулями")
    public CourseInfoResponse getCoursesWithModules(@PathVariable Long courseId) {
        return courseService.getCourseWithModules(courseId);
    }

    @PostMapping("/modules")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Добавить модуль в курс", description = "Создает новый учебный модуль в указанном курсе")
    public ModuleResponse createModule(@Valid @RequestBody ModuleRequest request) {
        return moduleService.createModule(request);
    }

    @PutMapping("/modules/{id}")
    @Operation(summary = "Обновить модуль", description = "Обновляет название, порядок или описание модуля")
    public ModuleResponse updateModule(@PathVariable Long id, @Valid @RequestBody ModuleRequest request) {
        return moduleService.updateModule(id, request);
    }

    @DeleteMapping("/modules/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Удалить модуль", description = "Удаляет модуль и его уроки")
    public void deleteModule(@PathVariable Long id) {
        moduleService.deleteModule(id);
    }

    @PostMapping("/modules/lessons")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Добавить урок в модуль", description = "Создает новый урок внутри указанного модуля")
    public LessonResponse createLesson(@Valid @RequestBody LessonRequest request) {
        return lessonService.createLesson(request);
    }

    @GetMapping("/modules/{moduleId}/lessons")
    @Operation(summary = "Уроки модуля", description = "Возвращает список всех уроков указанного модуля")
    public List<LessonResponse> getLessonsByModule(@PathVariable Long moduleId) {
        return lessonService.getLessonsByModule(moduleId);
    }

    @PutMapping("/modules/lessons/{id}")
    @Operation(summary = "Обновить урок", description = "Обновляет заголовок, контент или видео-ссылку урока")
    public LessonResponse updateLesson(@PathVariable Long id, @Valid @RequestBody LessonRequest request) {
        return lessonService.updateLesson(id, request);
    }

    @DeleteMapping("/modules/lessons/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Удалить урок", description = "Удаляет урок по его ID")
    public void deleteLesson(@PathVariable Long id) {
        lessonService.deleteLesson(id);
    }
}
