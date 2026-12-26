package org.orm_project.unit;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.orm_project.dto.request.QuestionAnswerRequest;
import org.orm_project.dto.request.QuizSubmissionRequest;
import org.orm_project.dto.response.QuizSubmissionResponse;
import org.orm_project.entity.*;
import org.orm_project.entity.Module;
import org.orm_project.entity.enums.EnrollmentStatus;
import org.orm_project.entity.enums.Role;
import org.orm_project.exceptions.BusinessLogicException;
import org.orm_project.exceptions.DuplicateResourceException;
import org.orm_project.repository.*;
import org.orm_project.service.QuizSubmissionService;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class QuizSubmissionServiceTest {

    @Mock private QuizSubmissionRepository quizSubmissionRepository;
    @Mock private QuizRepository quizRepository;
    @Mock private QuestionRepository questionRepository;
    @Mock private UserRepository userRepository;
    @Mock private EnrollmentRepository enrollmentRepository;
    @Mock private AnswerOptionRepository answerOptionRepository;

    @InjectMocks
    private QuizSubmissionService quizSubmissionService;

    private User student;
    private User teacher;
    private Quiz quiz;
    private Question q1;
    private Question q2;
    private AnswerOption q1Right;
    private AnswerOption q1Wrong;
    private AnswerOption q2Right1;
    private AnswerOption q2Right2;
    private AnswerOption q2Wrong;

    @BeforeEach
    void setUp() {
        student = new User();
        student.setId(1L);
        student.setRole(Role.STUDENT);

        teacher = new User();
        teacher.setId(2L);
        teacher.setRole(Role.TEACHER);

        Course course = new Course();
        course.setId(1L);
        Module module = new Module();
        module.setCourse(course);

        q1Right = new AnswerOption();
        q1Right.setId(1L);
        q1Right.setIsCorrect(true);

        q1Wrong = new AnswerOption();
        q1Wrong.setId(2L);
        q1Wrong.setIsCorrect(false);

        q1 = new Question();
        q1.setId(1L);
        q1.setOptions(List.of(q1Right, q1Wrong));

        q2Right1 = new AnswerOption();
        q2Right1.setId(3L);
        q2Right1.setIsCorrect(true);

        q2Right2 = new AnswerOption();
        q2Right2.setId(4L);
        q2Right2.setIsCorrect(true);

        q2Wrong = new AnswerOption();
        q2Wrong.setId(5L);
        q2Wrong.setIsCorrect(false);

        q2 = new Question();
        q2.setId(2L);
        q2.setOptions(List.of(q2Right1, q2Right2, q2Wrong));

        quiz = new Quiz();
        quiz.setId(1L);
        quiz.setModule(module);
        quiz.setQuestions(List.of(q1, q2));

        lenient().when(quizRepository.findById(quiz.getId())).thenReturn(Optional.of(quiz));
        lenient().when(questionRepository.findByQuizId(quiz.getId())).thenReturn(List.of(q1, q2));
        lenient().when(userRepository.findById(student.getId())).thenReturn(Optional.of(student));
        lenient().when(userRepository.findById(teacher.getId())).thenReturn(Optional.of(teacher));
        lenient().when(enrollmentRepository.existsByStudentIdAndCourseIdAndStatus(student.getId(), course.getId(), EnrollmentStatus.ACTIVE)).thenReturn(true);
        lenient().when(quizSubmissionRepository.save(any(QuizSubmission.class))).thenAnswer(inv -> {
            QuizSubmission sub = inv.getArgument(0);
            sub.setId(1L);
            return sub;
        });
        lenient().when(answerOptionRepository.findByQuestionId(q1.getId())).thenReturn(List.of(q1Right, q1Wrong));
        lenient().when(answerOptionRepository.findByQuestionId(q2.getId())).thenReturn(List.of(q2Right1, q2Right2, q2Wrong));
    }

    @Test
    void allCorrectAnswersShouldGiveMaxScore() {
        QuizSubmissionRequest req = new QuizSubmissionRequest(quiz.getId(), student.getId(), List.of(
                new QuestionAnswerRequest(q1.getId(), List.of(q1Right.getId())),
                new QuestionAnswerRequest(q2.getId(), List.of(q2Right1.getId(), q2Right2.getId()))
        ));

        QuizSubmissionResponse res = quizSubmissionService.submitQuiz(req);
        assertEquals(2, res.score());
    }

    @Test
    void allWrongAnswersShouldGiveZeroScore() {
        QuizSubmissionRequest req = new QuizSubmissionRequest(quiz.getId(), student.getId(), List.of(
                new QuestionAnswerRequest(q1.getId(), List.of(q1Wrong.getId())),
                new QuestionAnswerRequest(q2.getId(), List.of(q2Wrong.getId()))
        ));

        QuizSubmissionResponse res = quizSubmissionService.submitQuiz(req);
        assertEquals(0, res.score());
    }

    @Test
    void partialCorrectAnswersShouldGivePartialScore() {
        QuizSubmissionRequest req = new QuizSubmissionRequest(quiz.getId(), student.getId(), List.of(
                new QuestionAnswerRequest(q1.getId(), List.of(q1Right.getId())),
                new QuestionAnswerRequest(q2.getId(), List.of(q2Right1.getId()))
        ));

        QuizSubmissionResponse res = quizSubmissionService.submitQuiz(req);
        assertEquals(1, res.score());
    }

    @Test
    void missingQuestionsShouldThrowException() {
        QuizSubmissionRequest req = new QuizSubmissionRequest(quiz.getId(), student.getId(), List.of(
                new QuestionAnswerRequest(q1.getId(), List.of(q1Right.getId()))
        ));

        assertThrows(BusinessLogicException.class, () -> quizSubmissionService.submitQuiz(req));
    }

    @Test
    void optionFromAnotherQuestionShouldThrowException() {
        QuizSubmissionRequest req = new QuizSubmissionRequest(quiz.getId(), student.getId(), List.of(
                new QuestionAnswerRequest(q1.getId(), List.of(q2Right1.getId())),
                new QuestionAnswerRequest(q2.getId(), List.of(q2Right1.getId(), q2Right2.getId()))
        ));

        assertThrows(BusinessLogicException.class, () -> quizSubmissionService.submitQuiz(req));
    }

    @Test
    void duplicateQuestionShouldThrowException() {
        QuizSubmissionRequest req = new QuizSubmissionRequest(quiz.getId(), student.getId(), List.of(
                new QuestionAnswerRequest(q1.getId(), List.of(q1Right.getId())),
                new QuestionAnswerRequest(q1.getId(), List.of(q1Right.getId()))
        ));

        assertThrows(DuplicateResourceException.class, () -> quizSubmissionService.submitQuiz(req));
    }

    @Test
    void unenrolledUserShouldThrowException() {
        when(enrollmentRepository.existsByStudentIdAndCourseIdAndStatus(
                student.getId(), quiz.getModule().getCourse().getId(), EnrollmentStatus.ACTIVE
        )).thenReturn(false);

        QuizSubmissionRequest req = new QuizSubmissionRequest(quiz.getId(), student.getId(), List.of(
                new QuestionAnswerRequest(q1.getId(), List.of(q1Right.getId())),
                new QuestionAnswerRequest(q2.getId(), List.of(q2Right1.getId(), q2Right2.getId()))
        ));

        assertThrows(BusinessLogicException.class, () -> quizSubmissionService.submitQuiz(req));
    }

    @Test
    void nonStudentUserShouldThrowException() {
        QuizSubmissionRequest req = new QuizSubmissionRequest(quiz.getId(), teacher.getId(), List.of(
                new QuestionAnswerRequest(q1.getId(), List.of(q1Right.getId())),
                new QuestionAnswerRequest(q2.getId(), List.of(q2Right1.getId(), q2Right2.getId()))
        ));

        assertThrows(BusinessLogicException.class, () -> quizSubmissionService.submitQuiz(req));
    }

}
