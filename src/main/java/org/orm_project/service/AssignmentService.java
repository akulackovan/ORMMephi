package org.orm_project.service;

import lombok.RequiredArgsConstructor;
import org.orm_project.dto.request.AssignmentRequest;
import org.orm_project.dto.response.AssignmentResponse;
import org.orm_project.entity.Assignment;
import org.orm_project.entity.Lesson;
import org.orm_project.entity.User;
import org.orm_project.entity.enums.Role;
import org.orm_project.exceptions.BusinessLogicException;
import org.orm_project.exceptions.ResourceNotFoundException;
import org.orm_project.mapper.DtoMapper;
import org.orm_project.repository.AssignmentRepository;
import org.orm_project.repository.LessonRepository;
import org.orm_project.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AssignmentService {

    private final AssignmentRepository assignmentRepository;
    private final LessonRepository lessonRepository;
    private final UserRepository userRepository;

    @Transactional
    public AssignmentResponse createAssignment(AssignmentRequest request) {
        Lesson lesson = lessonRepository.findById(request.lessonId())
                .orElseThrow(() -> new ResourceNotFoundException("Lesson not found with id: " + request.lessonId()));

        validateCourseTeacher(lesson, request.teacherId());

        Assignment assignment = new Assignment();
        assignment.setLesson(lesson);
        assignment.setTitle(request.title());
        assignment.setDescription(request.description());
        assignment.setDueDate(request.dueDate());
        assignment.setMaxScore(request.maxScore());

        return DtoMapper.toAssignmentResponse(assignmentRepository.save(assignment));
    }

    @Transactional
    public AssignmentResponse updateAssignment(Long id, AssignmentRequest request) {
        Assignment assignment = assignmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Assignment not found with id: " + id));

        validateCourseTeacher(assignment.getLesson(), request.teacherId());

        if (!assignment.getLesson().getId().equals(request.lessonId())) {
            Lesson newLesson = lessonRepository.findById(request.lessonId())
                    .orElseThrow(() -> new ResourceNotFoundException("Lesson not found with id: " + request.lessonId()));
            validateCourseTeacher(newLesson, request.teacherId());
            assignment.setLesson(newLesson);
        }

        assignment.setTitle(request.title());
        assignment.setDescription(request.description());
        assignment.setDueDate(request.dueDate());
        assignment.setMaxScore(request.maxScore());

        return DtoMapper.toAssignmentResponse(assignmentRepository.save(assignment));
    }


    @Transactional
    public void deleteAssignment(Long id, Long teacherId) {
        Assignment assignment = assignmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Assignment not found with id: " + id));

        validateCourseTeacher(assignment.getLesson(), teacherId);

        assignmentRepository.delete(assignment);
    }

    public List<AssignmentResponse> getAssignmentsByLesson(Long lessonId) {

        if (!lessonRepository.existsById(lessonId)) {
            throw new ResourceNotFoundException(
                    "Lesson not found with id: " + lessonId
            );
        }

        return assignmentRepository.findByLessonId(lessonId)
                .stream()
                .map(DtoMapper::toAssignmentResponse)
                .toList();
    }

    private void validateCourseTeacher(Lesson lesson, Long teacherId) {
        User teacher = userRepository.findById(teacherId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + teacherId));

        if (teacher.getRole() != Role.TEACHER) {
            throw new BusinessLogicException("Only users with TEACHER role can manage assignments");
        }

        Long courseTeacherId = lesson.getModule().getCourse().getTeacher().getId();
        if (!courseTeacherId.equals(teacher.getId())) {
            throw new BusinessLogicException("Only the teacher of this course can manage its assignments");
        }
    }


}