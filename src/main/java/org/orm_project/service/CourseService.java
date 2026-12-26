package org.orm_project.service;

import lombok.RequiredArgsConstructor;
import org.orm_project.dto.request.CourseRequest;
import org.orm_project.dto.response.CourseInfoResponse;
import org.orm_project.dto.response.CourseResponse;
import org.orm_project.dto.response.ModuleResponse;
import org.orm_project.entity.Category;
import org.orm_project.entity.Course;
import org.orm_project.entity.Module;
import org.orm_project.entity.User;
import org.orm_project.entity.enums.Role;
import org.orm_project.exceptions.BusinessLogicException;
import org.orm_project.exceptions.ResourceNotFoundException;
import org.orm_project.mapper.DtoMapper;
import org.orm_project.repository.CategoryRepository;
import org.orm_project.repository.CourseRepository;
import org.orm_project.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CourseService {

    private final CourseRepository courseRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;

    public List<CourseResponse> getAllCourses() {
        return courseRepository.findAll()
                .stream()
                .map(DtoMapper::toCourseResponse)
                .toList();
    }

    public CourseResponse getCourseById(Long id) {
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with id: " + id));
        return DtoMapper.toCourseResponse(course);
    }

    public List<CourseResponse> getCoursesByCategoryId(Long categoryId) {
        if (!categoryRepository.existsById(categoryId)) {
            throw new ResourceNotFoundException("Category not found with id: " + categoryId);
        }

        return courseRepository.findByCategoryId(categoryId).stream()
                .map(DtoMapper::toCourseResponse)
                .toList();
    }

    public List<CourseResponse> getCoursesByTeacherId(Long teacherId) {
        User teacher = userRepository.findById(teacherId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + teacherId));

        if (teacher.getRole() != Role.TEACHER) {
            throw new BusinessLogicException("User with id " + teacher.getId() + " is not a teacher");
        }

        return courseRepository.findByTeacherId(teacherId).stream()
                .map(DtoMapper::toCourseResponse)
                .toList();
    }

    public CourseInfoResponse getCourseWithModules(Long id) {
        Course course = courseRepository.findByIdWithModules(id)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with id: " + id));

        List<ModuleResponse> modules = course.getModules().stream()
                .sorted(Comparator.comparing(Module::getId))
                .map(DtoMapper::toModuleResponse)
                .toList();

        return new CourseInfoResponse(
                DtoMapper.toCourseResponse(course),
                modules
        );
    }


    @Transactional
    public CourseResponse createCourse(CourseRequest request) {
        Category category = categoryRepository.findById(request.categoryId())
                .orElseThrow(
                        () -> new ResourceNotFoundException("Category not found with id: " + request.categoryId()));

        User teacher = userRepository.findById(request.teacherId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + request.teacherId()));

        if (teacher.getRole() != Role.TEACHER) {
            throw new BusinessLogicException("User with id " + teacher.getId() + " is not a teacher");
        }

        Course course = new Course();
        course.setTitle(request.title());
        course.setDescription(request.description());
        course.setDuration(request.duration());
        course.setStartDate(request.startDate());
        course.setCategory(category);
        course.setTeacher(teacher);

        return DtoMapper.toCourseResponse(courseRepository.save(course));
    }

    @Transactional
    public CourseResponse updateCourse(Long id, CourseRequest request) {
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with id: " + id));

        Category category = categoryRepository.findById(request.categoryId())
                .orElseThrow(
                        () -> new ResourceNotFoundException("Category not found with id: " + request.categoryId()));

        User teacher = userRepository.findById(request.teacherId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + request.teacherId()));

        if (teacher.getRole() != Role.TEACHER) {
            throw new BusinessLogicException("User is not a teacher");
        }

        course.setTitle(request.title());
        course.setDescription(request.description());
        course.setDuration(request.duration());
        course.setStartDate(request.startDate());
        course.setCategory(category);
        course.setTeacher(teacher);

        return DtoMapper.toCourseResponse(course);
    }

    @Transactional
    public void deleteCourse(Long id) {
        if (!courseRepository.existsById(id)) {
            throw new ResourceNotFoundException("Course not found with id: " + id);
        }
        courseRepository.deleteById(id);
    }
}
