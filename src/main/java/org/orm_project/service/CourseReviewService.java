package org.orm_project.service;

import lombok.RequiredArgsConstructor;
import org.orm_project.dto.request.CourseReviewRequest;
import org.orm_project.dto.response.CourseReviewResponse;
import org.orm_project.entity.Course;
import org.orm_project.entity.CourseReview;
import org.orm_project.entity.User;
import org.orm_project.entity.enums.EnrollmentStatus;
import org.orm_project.entity.enums.Role;
import org.orm_project.exceptions.BusinessLogicException;
import org.orm_project.exceptions.DuplicateResourceException;
import org.orm_project.exceptions.ResourceNotFoundException;
import org.orm_project.mapper.DtoMapper;
import org.orm_project.repository.CourseRepository;
import org.orm_project.repository.CourseReviewRepository;
import org.orm_project.repository.EnrollmentRepository;
import org.orm_project.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CourseReviewService {

    private final CourseReviewRepository reviewRepository;
    private final CourseRepository courseRepository;
    private final UserRepository userRepository;
    private final EnrollmentRepository enrollmentRepository;

    @Transactional
    public CourseReviewResponse createReview(CourseReviewRequest request) {
        Course course = courseRepository.findById(request.courseId())
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with id: " + request.courseId()));
        User student = userRepository.findById(request.studentId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + request.studentId()));

        if (student.getRole() != Role.STUDENT) {
            throw new BusinessLogicException("User is not student");
        }

        boolean hasEnrollment = enrollmentRepository.findByStudentIdAndCourseId(student.getId(), course.getId())
                .filter(e -> e.getStatus() != EnrollmentStatus.CANCELLED)
                .isPresent();
        if (!hasEnrollment) {
            throw new BusinessLogicException("User is not enrollment");
        }

        if (reviewRepository.existsByCourseIdAndStudentId(request.courseId(), request.studentId())) {
            throw new DuplicateResourceException("Student has already reviewed this course");
        }

        CourseReview review = new CourseReview();
        review.setCourse(course);
        review.setStudent(student);
        review.setRating(request.rating());
        review.setComment(request.comment());
        review.setCreatedAt(LocalDateTime.now());

        return DtoMapper.toCourseReviewResponse(reviewRepository.save(review));
    }


    public List<CourseReviewResponse> getReviewsByCourse(Long courseId) {
        return reviewRepository.findByCourseId(courseId).stream().map(DtoMapper::toCourseReviewResponse).toList();
    }

    @Transactional
    public CourseReviewResponse updateReview(Long id, CourseReviewRequest request) {
        CourseReview review = reviewRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Review not found with id: " + id));
        review.setRating(request.rating());
        review.setComment(request.comment());
        return DtoMapper.toCourseReviewResponse(reviewRepository.save(review));
    }

    @Transactional
    public void deleteReview(Long id) {
        CourseReview review = reviewRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Review not found with id: " + id));
        reviewRepository.delete(review);
    }


}
