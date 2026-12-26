package org.orm_project.service;

import lombok.RequiredArgsConstructor;
import org.orm_project.dto.request.UserRequest;
import org.orm_project.dto.response.StudentStatsResponse;
import org.orm_project.dto.response.UserResponse;
import org.orm_project.entity.Profile;
import org.orm_project.entity.QuizSubmission;
import org.orm_project.entity.Submission;
import org.orm_project.entity.User;
import org.orm_project.entity.enums.EnrollmentStatus;
import org.orm_project.entity.enums.Role;
import org.orm_project.exceptions.BusinessLogicException;
import org.orm_project.exceptions.DuplicateResourceException;
import org.orm_project.exceptions.ResourceNotFoundException;
import org.orm_project.mapper.DtoMapper;
import org.orm_project.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository userRepository;
    private final ProfileRepository profileRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final SubmissionRepository submissionRepository;
    private final QuizSubmissionRepository quizSubmissionRepository;

    @Transactional
    public UserResponse createUser(UserRequest request) {

        if (userRepository.existsByEmail(request.email())) {
            throw new DuplicateResourceException("User with email " + request.email() + " already exists");
        }

        User user = new User();
        user.setName(request.name());
        user.setEmail(request.email());
        user.setRole(request.role());

        User savedUser = userRepository.save(user);

        boolean hasBio = request.bio() != null && !request.bio().isBlank();
        boolean hasAvatar = request.avatarUrl() != null && !request.avatarUrl().isBlank();

        if (hasBio || hasAvatar) {
            Profile profile = new Profile();
            profile.setUser(savedUser);
            profile.setBio(request.bio());
            profile.setAvatarUrl(request.avatarUrl());
            savedUser.setProfile(profile);
            profileRepository.save(profile);
        }

        return DtoMapper.toUserResponse(savedUser);
    }

    public UserResponse getUserById(Long id) {

        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));

        return DtoMapper.toUserResponse(user);
    }

    public List<UserResponse> getAllUsers() {

        return userRepository.findAll().stream().map(DtoMapper::toUserResponse).toList();
    }

    @Transactional
    public UserResponse updateUser(Long id, UserRequest request) {

        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));

        if (!user.getEmail().equals(request.email()) && userRepository.existsByEmail(request.email())) {
            throw new DuplicateResourceException("User with email " + request.email() + " already exists");
        }

        user.setName(request.name());
        user.setEmail(request.email());
        user.setRole(request.role());

        boolean hasBio = request.bio() != null && !request.bio().isBlank();
        boolean hasAvatar = request.avatarUrl() != null && !request.avatarUrl().isBlank();

        if (hasBio || hasAvatar) {
            Profile profile = user.getProfile();
            if (profile == null) {
                profile = new Profile();
                profile.setUser(user);
                user.setProfile(profile);
            }
            profile.setBio(request.bio());
            profile.setAvatarUrl(request.avatarUrl());
            profileRepository.save(profile);
        }


        return DtoMapper.toUserResponse(user);
    }

    @Transactional
    public void deleteUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));

        if (user.getRole() == Role.TEACHER && !user.getCoursesTaught().isEmpty()) {
            throw new BusinessLogicException("Cant delete teacher with courses");
        }

        userRepository.delete(user);
    }


    @Transactional(readOnly = true)
    public StudentStatsResponse getStudentStats(Long studentId) {
        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + studentId));

        if (student.getRole() != Role.STUDENT) {
            throw new BusinessLogicException("User with id " + studentId + " is not a student");
        }

        int activeCourses = (int) enrollmentRepository.findByStudentId(studentId).stream()
                .filter(e -> e.getStatus() == EnrollmentStatus.ACTIVE)
                .count();

        var submissions = submissionRepository.findByStudentId(studentId);
        int gradedCount = (int) submissions.stream().filter(s -> s.getScore() != null).count();
        double avgHomework = submissions.stream()
                .filter(s -> s.getScore() != null)
                .mapToInt(Submission::getScore)
                .average()
                .orElse(0.0);

        var quizSubs = quizSubmissionRepository.findByStudentId(studentId);
        double avgQuiz = quizSubs.stream()
                .mapToInt(QuizSubmission::getScore)
                .average()
                .orElse(0.0);

        return new StudentStatsResponse(studentId, activeCourses, gradedCount, avgHomework, quizSubs.size(), avgQuiz);
    }

}
