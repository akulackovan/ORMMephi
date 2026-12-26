package org.orm_project.mapper;

import org.orm_project.dto.response.*;
import org.orm_project.entity.*;
import org.orm_project.entity.Module;

import java.util.List;

public final class DtoMapper {

    private DtoMapper() {
    }

    public static UserResponse toUserResponse(User user) {
        return new UserResponse(user.getId(), user.getName(), user.getEmail(), user.getRole().name());
    }

    public static ProfileResponse toProfileResponse(Profile profile) {
        return new ProfileResponse(profile.getId(), toUserResponse(profile.getUser()), profile.getBio(),
                profile.getAvatarUrl());
    }

    public static CategoryResponse toCategoryResponse(Category category) {
        return new CategoryResponse(category.getId(), category.getName());
    }

    public static TagResponse toTagResponse(Tag tag) {
        return new TagResponse(tag.getId(), tag.getName());
    }

    public static CourseResponse toCourseResponse(Course course) {
        List<String> tagNames = course.getTags() == null ? List.of() :
                course.getTags().stream()
                .map(Tag::getName)
                .toList();

        return new CourseResponse(course.getId(), course.getTitle(), course.getDescription(), course.getDuration(),
                course.getStartDate(), course.getCategory().getName(), course.getTeacher().getName(), tagNames);
    }

    public static ModuleResponse toModuleResponse(Module module) {
        return new ModuleResponse(module.getId(), toCourseResponse(module.getCourse()), module.getTitle(),
                module.getOrderIndex(), module.getDescription());
    }

    public static LessonResponse toLessonResponse(Lesson lesson) {
        return new LessonResponse(lesson.getId(), toModuleResponse(lesson.getModule()), lesson.getTitle(),
                lesson.getContent(), lesson.getVideoUrl());
    }

    public static AssignmentResponse toAssignmentResponse(Assignment assignment) {
        return new AssignmentResponse(assignment.getId(), assignment.getTitle(), assignment.getDescription(),
                assignment.getDueDate(), assignment.getMaxScore());
    }

    public static SubmissionResponse toSubmissionResponse(Submission submission) {
        return new SubmissionResponse(submission.getId(), toAssignmentResponse(submission.getAssignment()),
                toUserResponse(submission.getStudent()), submission.getSubmittedAt(), submission.getContent(),
                submission.getScore(), submission.getFeedback());
    }

    public static EnrollmentResponse toEnrollmentResponse(Enrollment enrollment) {
        return new EnrollmentResponse(enrollment.getId(), toUserResponse(enrollment.getStudent()),
                toCourseResponse(enrollment.getCourse()), enrollment.getEnrollDate(), enrollment.getStatus().name());
    }

    public static AnswerOptionResponse toAnswerOptionResponse(AnswerOption option) {
        return new AnswerOptionResponse(option.getId(), option.getText(), option.getIsCorrect());
    }

    public static QuestionResponse toQuestionResponse(Question question) {
        List<AnswerOptionResponse> options = question.getOptions().stream().map(DtoMapper::toAnswerOptionResponse)
                .toList();
        return new QuestionResponse(question.getId(), question.getText(), question.getType().name(), options);
    }

    public static QuizSummaryResponse toQuizSummaryResponse(Quiz quiz) {
        return new QuizSummaryResponse(quiz.getId(), quiz.getTitle(), quiz.getTimeLimit());
    }

    public static QuizSubmissionResponse toQuizSubmissionResponse(QuizSubmission submission) {
        return new QuizSubmissionResponse(submission.getId(), toQuizSummaryResponse(submission.getQuiz()),
                toUserResponse(submission.getStudent()), submission.getScore(), submission.getTakenAt());
    }

    public static QuizResponse toQuizResponse(Quiz quiz) {
        List<QuestionResponse> questions = quiz.getQuestions().stream().map(DtoMapper::toQuestionResponse).toList();
        List<QuizSubmissionResponse> submissions = quiz.getSubmissions().stream()
                .map(DtoMapper::toQuizSubmissionResponse).toList();
        return new QuizResponse(quiz.getId(), toModuleResponse(quiz.getModule()), quiz.getTitle(), quiz.getTimeLimit(),
                questions, submissions);
    }

    public static CourseReviewResponse toCourseReviewResponse(CourseReview r) {
        return new CourseReviewResponse(r.getId(), r.getCourse().getId(), r.getStudent().getId(), r.getRating(),
                r.getComment(), r.getCreatedAt());
    }
}
