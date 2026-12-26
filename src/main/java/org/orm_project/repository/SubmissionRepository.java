package org.orm_project.repository;

import org.orm_project.entity.Submission;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SubmissionRepository extends JpaRepository<Submission, Long> {

    List<Submission> findByAssignmentId(Long assignmentId);

    List<Submission> findByStudentId(Long studentId);

    boolean existsByAssignmentIdAndStudentId(Long assignmentId, Long studentId);

}