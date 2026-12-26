package org.orm_project.service;

import lombok.RequiredArgsConstructor;
import org.orm_project.dto.request.ModuleRequest;
import org.orm_project.dto.response.ModuleResponse;
import org.orm_project.entity.Course;
import org.orm_project.entity.Module;
import org.orm_project.exceptions.DuplicateResourceException;
import org.orm_project.exceptions.ResourceNotFoundException;
import org.orm_project.mapper.DtoMapper;
import org.orm_project.repository.CourseRepository;
import org.orm_project.repository.ModuleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ModuleService {

    private final ModuleRepository moduleRepository;
    private final CourseRepository courseRepository;

    @Transactional
    public ModuleResponse createModule(ModuleRequest request) {

        Course course = courseRepository.findById(request.courseId())
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with id: " + request.courseId()));

        checkOrderIndex(request.courseId(), request.orderIndex(), null);

        Module module = new Module();
        module.setCourse(course);
        module.setTitle(request.title());
        module.setOrderIndex(request.orderIndex());
        module.setDescription(request.description());

        Module savedModule = moduleRepository.save(module);

        return DtoMapper.toModuleResponse(savedModule);
    }

    public ModuleResponse getModuleById(Long id) {

        Module module = moduleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Module not found with id: " + id));

        return DtoMapper.toModuleResponse(module);
    }

    public List<ModuleResponse> getModulesByCourse(Long courseId) {

        if (!courseRepository.existsById(courseId)) {
            throw new ResourceNotFoundException("Course not found with id: " + courseId);
        }

        return moduleRepository.findByCourseId(courseId).stream()
                .sorted((a, b) -> a.getOrderIndex().compareTo(b.getOrderIndex())).map(DtoMapper::toModuleResponse)
                .toList();
    }

    @Transactional
    public ModuleResponse updateModule(Long id, ModuleRequest request) {

        Module module = moduleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Module not found with id: " + id));

        Course course = courseRepository.findById(request.courseId())
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with id: " + request.courseId()));

        checkOrderIndex(request.courseId(), request.orderIndex(), id);

        module.setCourse(course);
        module.setTitle(request.title());
        module.setOrderIndex(request.orderIndex());
        module.setDescription(request.description());

        return DtoMapper.toModuleResponse(module);
    }

    @Transactional
    public void deleteModule(Long id) {

        Module module = moduleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Module not found with id: " + id));

        moduleRepository.delete(module);
    }

    private void checkOrderIndex(Long courseId, Integer orderIndex, Long excludedModuleId) {

        boolean alreadyExists = moduleRepository.findByCourseId(courseId).stream().anyMatch(
                module -> module.getOrderIndex().equals(orderIndex) && !module.getId().equals(excludedModuleId));

        if (alreadyExists) {
            throw new DuplicateResourceException(
                    "Module with order index " + orderIndex + " already exists in this course");
        }
    }

}
