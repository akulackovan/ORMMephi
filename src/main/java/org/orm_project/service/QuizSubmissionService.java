package org.orm_project.service;

import lombok.RequiredArgsConstructor;
import org.orm_project.dto.request.QuestionAnswerRequest;
import org.orm_project.dto.request.QuizSubmissionRequest;
import org.orm_project.dto.response.QuizSubmissionResponse;
import org.orm_project.entity.*;
import org.orm_project.entity.enums.EnrollmentStatus;
import org.orm_project.entity.enums.QuestionType;
import org.orm_project.entity.enums.Role;
import org.orm_project.exceptions.BusinessLogicException;
import org.orm_project.exceptions.DuplicateResourceException;
import org.orm_project.exceptions.ResourceNotFoundException;
import org.orm_project.mapper.DtoMapper;
import org.orm_project.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class QuizSubmissionService {

    private final QuizSubmissionRepository quizSubmissionRepository;
    private final QuizRepository quizRepository;
    private final UserRepository userRepository;
    private final QuestionRepository questionRepository;
    private final AnswerOptionRepository answerOptionRepository;
    private final EnrollmentRepository enrollmentRepository;

    @Transactional
    public QuizSubmissionResponse submitQuiz(QuizSubmissionRequest request) {

        Quiz quiz = quizRepository.findById(request.quizId())
                .orElseThrow(() -> new ResourceNotFoundException("Quiz not found with id: " + request.quizId()));

        User student = userRepository.findById(request.studentId())
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + request.studentId()));

        Long courseId = quiz.getModule().getCourse().getId();
        if (!enrollmentRepository.existsByStudentIdAndCourseIdAndStatus(
                student.getId(), courseId, EnrollmentStatus.ACTIVE)) {
            throw new BusinessLogicException("Student is not actively enrolled in this course");
        }

        if (student.getRole() != Role.STUDENT) {
            throw new BusinessLogicException("User with id " + request.studentId() + " is not a student");
        }

        List<Question> questions = questionRepository.findByQuizId(quiz.getId());

        if (questions.isEmpty()) {
            throw new BusinessLogicException("Cannot submit a quiz without questions");
        }

        Map<Long, Question> questionsById = questions.stream()
                .collect(Collectors.toMap(Question::getId, Function.identity()));

        Set<Long> submittedQuestionIds = new HashSet<>();
        int score = 0;

        for (QuestionAnswerRequest answer : request.answers()) {

            Question question = questionsById.get(answer.questionId());

            if (question == null) {
                throw new BusinessLogicException(
                        "Question with id " + answer.questionId() + " does not belong to this quiz");
            }

            if (!submittedQuestionIds.add(answer.questionId())) {
                throw new DuplicateResourceException("Duplicate answer for question: " + answer.questionId());
            }

            Set<Long> selectedOptionIds = new HashSet<>(answer.answerOptionIds());

            if (selectedOptionIds.size() != answer.answerOptionIds().size()) {
                throw new DuplicateResourceException("Duplicate answer options for question: " + answer.questionId());
            }

            if (question.getType() == QuestionType.SINGLE_CHOICE && selectedOptionIds.size() > 1) {
                throw new BusinessLogicException("Single-choice question allows only one answer");
            }

            List<AnswerOption> options = answerOptionRepository.findByQuestionId(question.getId());

            Set<Long> correctOptionIds = options.stream().filter(AnswerOption::getIsCorrect).map(AnswerOption::getId)
                    .collect(Collectors.toSet());

            Set<Long> existingOptionIds = options.stream().map(AnswerOption::getId).collect(Collectors.toSet());

            if (!existingOptionIds.containsAll(selectedOptionIds)) {
                throw new BusinessLogicException(
                        "Selected answer option does not belong to question: " + question.getId());
            }

            if (selectedOptionIds.equals(correctOptionIds)) {
                score++;
            }
        }

        if (submittedQuestionIds.size() != questions.size()) {
            throw new BusinessLogicException("Answers must be provided for every question in the quiz");
        }

        QuizSubmission submission = new QuizSubmission();
        submission.setQuiz(quiz);
        submission.setStudent(student);
        submission.setScore(score);
        submission.setTakenAt(LocalDateTime.now());

        QuizSubmission savedSubmission = quizSubmissionRepository.save(submission);

        return DtoMapper.toQuizSubmissionResponse(savedSubmission);
    }

    public List<QuizSubmissionResponse> getSubmissionsByQuiz(Long quizId) {

        if (!quizRepository.existsById(quizId)) {
            throw new ResourceNotFoundException("Quiz not found with id: " + quizId);
        }

        return quizSubmissionRepository.findByQuizId(quizId).stream().map(DtoMapper::toQuizSubmissionResponse).toList();
    }

    public List<QuizSubmissionResponse> getSubmissionsByStudent(Long studentId) {

        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + studentId));

        if (student.getRole() != Role.STUDENT) {
            throw new BusinessLogicException("User with id " + studentId + " is not a student");
        }

        return quizSubmissionRepository.findByStudentId(studentId).stream().map(DtoMapper::toQuizSubmissionResponse)
                .toList();
    }

}
