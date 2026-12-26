package org.orm_project.service;

import lombok.RequiredArgsConstructor;
import org.orm_project.dto.request.GradeSubmissionRequest;
import org.orm_project.dto.request.SubmissionRequest;
import org.orm_project.dto.response.SubmissionResponse;
import org.orm_project.entity.Assignment;
import org.orm_project.entity.Submission;
import org.orm_project.entity.User;
import org.orm_project.entity.enums.EnrollmentStatus;
import org.orm_project.entity.enums.Role;
import org.orm_project.exceptions.BusinessLogicException;
import org.orm_project.exceptions.ResourceNotFoundException;
import org.orm_project.mapper.DtoMapper;
import org.orm_project.repository.AssignmentRepository;
import org.orm_project.repository.EnrollmentRepository;
import org.orm_project.repository.SubmissionRepository;
import org.orm_project.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SubmissionService {

    private final AssignmentRepository assignmentRepository;
    private final UserRepository userRepository;
    private final SubmissionRepository submissionRepository;
    private final EnrollmentRepository enrollmentRepository;

    @Transactional
    public SubmissionResponse submitAssignment(SubmissionRequest request) {

        User student = userRepository.findById(request.studentId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + request.studentId()));

        if (student.getRole() != Role.STUDENT) {
            throw new BusinessLogicException("User with id " + request.studentId() + " is not a student");
        }

        Assignment assignment = assignmentRepository.findById(request.assignmentId()).orElseThrow(
                () -> new ResourceNotFoundException("Assignment not found with id: " + request.assignmentId()));

        Long courseId = assignment.getLesson().getModule().getCourse().getId();
        if (!enrollmentRepository.existsByStudentIdAndCourseIdAndStatus(student.getId(), courseId,
                EnrollmentStatus.ACTIVE)) {
            throw new BusinessLogicException("Student is not actively enrolled in this course");
        }
        if (assignment.getDueDate() != null && assignment.getDueDate().isBefore(LocalDate.now())) {
            throw new BusinessLogicException("Assignment deadline has already passed");
        }
        Submission submission = new Submission();
        submission.setAssignment(assignment);
        submission.setStudent(student);
        submission.setContent(request.content());
        submission.setSubmittedAt(LocalDateTime.now());

        Submission savedSubmission = submissionRepository.save(submission);

        return DtoMapper.toSubmissionResponse(savedSubmission);
    }

    @Transactional
    public SubmissionResponse gradeSubmission(Long submissionId, GradeSubmissionRequest request) {
        Submission submission = submissionRepository.findById(submissionId)
                .orElseThrow(() -> new ResourceNotFoundException("Submission not found with id: " + submissionId));
        User teacher = userRepository.findById(request.teacherId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + request.teacherId()));

        if (teacher.getRole() != Role.TEACHER) {
            throw new BusinessLogicException("Only users with TEACHER role can grade submissions");
        }

        Long courseTeacherId = submission.getAssignment().getLesson().getModule().getCourse().getTeacher().getId();
        if (!courseTeacherId.equals(teacher.getId())) {
            throw new BusinessLogicException("Only the teacher of this course can grade submissions");
        }

        Integer maxScore = submission.getAssignment().getMaxScore();

        if (request.score() > maxScore) {
            throw new BusinessLogicException("Score cannot exceed maximum score: " + maxScore);
        }

        submission.setScore(request.score());
        submission.setFeedback(request.feedback());

        return DtoMapper.toSubmissionResponse(submission);
    }

    public List<SubmissionResponse> getSubmissionsByAssignment(Long assignmentId) {
        if (!assignmentRepository.existsById(assignmentId)) {
            throw new ResourceNotFoundException("Assignment not found with id: " + assignmentId);
        }

        return submissionRepository.findByAssignmentId(assignmentId).stream().map(DtoMapper::toSubmissionResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public SubmissionResponse getSubmissionById(Long id) {
        Submission submission = submissionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Submission not found with id: " + id));
        return DtoMapper.toSubmissionResponse(submission);
    }

    public List<SubmissionResponse> getSubmissionsByStudent(Long studentId) {

        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + studentId));

        if (student.getRole() != Role.STUDENT) {
            throw new BusinessLogicException("User with id " + studentId + " is not a student");
        }

        return submissionRepository.findByStudentId(studentId).stream().map(DtoMapper::toSubmissionResponse).toList();
    }

}