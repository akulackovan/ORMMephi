package org.orm_project.service;

import lombok.RequiredArgsConstructor;
import org.orm_project.dto.request.LessonRequest;
import org.orm_project.dto.response.LessonResponse;
import org.orm_project.entity.Lesson;
import org.orm_project.entity.Module;
import org.orm_project.exceptions.ResourceNotFoundException;
import org.orm_project.mapper.DtoMapper;
import org.orm_project.repository.LessonRepository;
import org.orm_project.repository.ModuleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class LessonService {

    private final LessonRepository lessonRepository;
    private final ModuleRepository moduleRepository;

    @Transactional
    public LessonResponse createLesson(LessonRequest request) {

        Module module = moduleRepository.findById(request.moduleId())
                .orElseThrow(() -> new ResourceNotFoundException("Module not found with id: " + request.moduleId()));

        Lesson lesson = new Lesson();
        lesson.setModule(module);
        lesson.setTitle(request.title());
        lesson.setContent(request.content());
        lesson.setVideoUrl(request.videoUrl());

        Lesson savedLesson = lessonRepository.save(lesson);

        return DtoMapper.toLessonResponse(savedLesson);
    }

    public LessonResponse getLessonById(Long id) {

        Lesson lesson = lessonRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Lesson not found with id: " + id));

        return DtoMapper.toLessonResponse(lesson);
    }

    public List<LessonResponse> getLessonsByModule(Long moduleId) {

        if (!moduleRepository.existsById(moduleId)) {
            throw new ResourceNotFoundException("Module not found with id: " + moduleId);
        }

        return lessonRepository.findByModuleId(moduleId).stream().map(DtoMapper::toLessonResponse).toList();
    }

    @Transactional
    public LessonResponse updateLesson(Long id, LessonRequest request) {

        Lesson lesson = lessonRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Lesson not found with id: " + id));

        Module module = moduleRepository.findById(request.moduleId())
                .orElseThrow(() -> new ResourceNotFoundException("Module not found with id: " + request.moduleId()));

        lesson.setModule(module);
        lesson.setTitle(request.title());
        lesson.setContent(request.content());
        lesson.setVideoUrl(request.videoUrl());

        return DtoMapper.toLessonResponse(lesson);
    }

    @Transactional
    public void deleteLesson(Long id) {

        Lesson lesson = lessonRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Lesson not found with id: " + id));

        lessonRepository.delete(lesson);
    }

}
