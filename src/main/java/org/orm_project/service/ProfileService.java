package org.orm_project.service;

import lombok.RequiredArgsConstructor;
import org.orm_project.dto.request.ProfileRequest;
import org.orm_project.dto.response.ProfileResponse;
import org.orm_project.dto.response.UserResponse;
import org.orm_project.entity.Profile;
import org.orm_project.entity.User;
import org.orm_project.exceptions.BusinessLogicException;
import org.orm_project.exceptions.ResourceNotFoundException;
import org.orm_project.repository.ProfileRepository;
import org.orm_project.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProfileService {

    private final ProfileRepository profileRepository;
    private final UserRepository userRepository;

    @Transactional
    public ProfileResponse createProfile(ProfileRequest request) {

        User user = userRepository.findById(request.userId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + request.userId()));

        if (profileRepository.findByUserId(request.userId()).isPresent()) {
            throw new BusinessLogicException("Profile already exists for user with id: " + request.userId());
        }

        Profile profile = new Profile();
        profile.setUser(user);
        profile.setBio(request.bio());
        profile.setAvatarUrl(request.avatarUrl());

        Profile savedProfile = profileRepository.save(profile);

        return mapToResponse(savedProfile);
    }

    public ProfileResponse getProfileByUserId(Long userId) {

        Profile profile = profileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Profile not found for user with id: " + userId));

        return mapToResponse(profile);
    }

    @Transactional
    public ProfileResponse updateProfile(Long userId, ProfileRequest request) {

        if (!userId.equals(request.userId())) {
            throw new BusinessLogicException("User ID in request must match the path user ID");
        }

        Profile profile = profileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Profile not found for user with id: " + userId));

        profile.setBio(request.bio());
        profile.setAvatarUrl(request.avatarUrl());

        return mapToResponse(profile);
    }

    @Transactional
    public void deleteProfile(Long userId) {

        Profile profile = profileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Profile not found for user with id: " + userId));

        profileRepository.delete(profile);
    }

    private ProfileResponse mapToResponse(Profile profile) {

        User user = profile.getUser();

        return new ProfileResponse(profile.getId(),
                new UserResponse(user.getId(), user.getName(), user.getEmail(), user.getRole().name()),
                profile.getBio(), profile.getAvatarUrl());
    }
}
