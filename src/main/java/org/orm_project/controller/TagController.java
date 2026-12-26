package org.orm_project.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.orm_project.dto.request.TagRequest;
import org.orm_project.dto.response.TagResponse;
import org.orm_project.service.TagService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tags")
@RequiredArgsConstructor
@Tag(name = "Теги", description = "Управление тегами курсов")
public class TagController {

    private final TagService tagService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Создать тег")
    public TagResponse createTag(@Valid @RequestBody TagRequest request) {
        return tagService.createTag(request);
    }

    @GetMapping
    @Operation(summary = "Получить все теги")
    public List<TagResponse> getAllTags() {
        return tagService.getAllTags();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Получить тег по ID")
    public TagResponse getTagById(@PathVariable Long id) {
        return tagService.getTagById(id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Обновить тег")
    public TagResponse updateTag(@PathVariable Long id, @Valid @RequestBody TagRequest request) {
        return tagService.updateTag(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Удалить тег")
    public void deleteTag(@PathVariable Long id) {
        tagService.deleteTag(id);
    }

    @PostMapping("/{tagId}/course/{courseId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Добавить тег к курсу", description = "Связывает существующий тег с курсом (ManyToMany)")
    public void addTagToCourse(@PathVariable Long tagId, @PathVariable Long courseId) {
        tagService.addTagToCourse(courseId, tagId);
    }

    @DeleteMapping("/{tagId}/course/{courseId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Удалить тег у курса", description = "Отвязывает тег от курса без удаления самого тега из справочника")
    public void removeTagFromCourse(@PathVariable Long tagId, @PathVariable Long courseId) {
        tagService.removeTagFromCourse(courseId, tagId);
    }

}
