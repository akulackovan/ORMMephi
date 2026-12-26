package org.orm_project.service;

import lombok.RequiredArgsConstructor;
import org.orm_project.dto.response.EnrollmentResponse;
import org.orm_project.entity.Course;
import org.orm_project.entity.Enrollment;
import org.orm_project.entity.User;
import org.orm_project.entity.enums.EnrollmentStatus;
import org.orm_project.entity.enums.Role;
import org.orm_project.exceptions.BusinessLogicException;
import org.orm_project.exceptions.DuplicateResourceException;
import org.orm_project.exceptions.ResourceNotFoundException;
import org.orm_project.mapper.DtoMapper;
import org.orm_project.repository.CourseRepository;
import org.orm_project.repository.EnrollmentRepository;
import org.orm_project.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final UserRepository userRepository;
    private final CourseRepository courseRepository;

    @Transactional
    public EnrollmentResponse enrollStudent(Long userId, Long courseId) {

        User student = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        if (student.getRole() != Role.STUDENT) {
            throw new DuplicateResourceException("User with id " + userId + " is not a student");
        }

        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with id: " + courseId));

        Optional<Enrollment> existingOpt = enrollmentRepository.findByStudentIdAndCourseId(userId, courseId);
        if (existingOpt.isPresent()) {
            Enrollment existing = existingOpt.get();
            if (existing.getStatus() == EnrollmentStatus.CANCELLED) {
                existing.setStatus(EnrollmentStatus.ACTIVE);
                existing.setEnrollDate(LocalDate.now());
                return DtoMapper.toEnrollmentResponse(enrollmentRepository.save(existing));
            }
            throw new DuplicateResourceException("Student is already enrolled in this course");
        }

        Enrollment enrollment = new Enrollment();
        enrollment.setStudent(student);
        enrollment.setCourse(course);
        enrollment.setEnrollDate(LocalDate.now());
        enrollment.setStatus(EnrollmentStatus.ACTIVE);

        Enrollment savedEnrollment = enrollmentRepository.save(enrollment);

        return DtoMapper.toEnrollmentResponse(savedEnrollment);
    }

    @Transactional(readOnly = true)
    public List<EnrollmentResponse> getStudentEnrollments(Long userId) {
        User student = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        if (student.getRole() != Role.STUDENT) {
            throw new BusinessLogicException("User with id " + userId + " is not a student");
        }

        return enrollmentRepository.findByStudentId(userId).stream().map(DtoMapper::toEnrollmentResponse).toList();
    }

    @Transactional
    public EnrollmentResponse cancelEnrollment(Long userId, Long courseId) {

        Enrollment enrollment = enrollmentRepository.findByStudentIdAndCourseId(userId, courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Enrollment not found"));

        enrollment.setStatus(EnrollmentStatus.CANCELLED);

        return DtoMapper.toEnrollmentResponse(enrollment);
    }

    @Transactional(readOnly = true)
    public List<EnrollmentResponse> getCourseEnrollments(Long courseId) {
        if (!courseRepository.existsById(courseId)) {
            throw new ResourceNotFoundException("Course not found with id: " + courseId);
        }
        return enrollmentRepository.findByCourseId(courseId).stream()
                .map(DtoMapper::toEnrollmentResponse)
                .toList();
    }


}