package com.twowheeler.platform.service.user;

import com.twowheeler.common.exception.ApiException;
import com.twowheeler.platform.dto.user.*;
import com.twowheeler.platform.entity.user.*;
import com.twowheeler.platform.repository.user.UserProfileRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserProfileRepository userProfileRepository;

    @Transactional
    public UserProfileDto createProfile(CreateUserProfileRequest request) {
        if (userProfileRepository.existsByPhoneNumber(request.getPhoneNumber())) {
            throw ApiException.conflict("USER_ALREADY_EXISTS",
                "User with phone number already exists: " + request.getPhoneNumber());
        }

        UserProfile profile = UserProfile.builder()
            .cognitoSub(request.getCognitoSub())
            .phoneNumber(request.getPhoneNumber())
            .email(request.getEmail())
            .fullName(request.getFullName())
            .role(UserProfile.UserRole.valueOf(request.getRole()))
            .build();

        UserProfile saved = userProfileRepository.save(profile);
        log.info("User profile created: userId={} role={}", saved.getId(), saved.getRole());
        return UserProfileDto.from(saved);
    }

    @Transactional(readOnly = true)
    public UserProfileDto getProfileByUserId(UUID userId) {
        return userProfileRepository.findById(userId)
            .map(UserProfileDto::from)
            .orElseThrow(() -> ApiException.notFound("UserProfile", userId.toString()));
    }

    @Transactional(readOnly = true)
    public UserProfileDto getProfileByCognitoSub(String cognitoSub) {
        return userProfileRepository.findByCognitoSub(cognitoSub)
            .map(UserProfileDto::from)
            .orElseThrow(() -> ApiException.notFound("UserProfile", cognitoSub));
    }

    @Transactional
    public UserProfileDto updateProfile(UUID userId, UpdateUserProfileRequest request) {
        UserProfile profile = userProfileRepository.findById(userId)
            .orElseThrow(() -> ApiException.notFound("UserProfile", userId.toString()));

        if (request.getFullName() != null) profile.setFullName(request.getFullName());
        if (request.getEmail() != null)    profile.setEmail(request.getEmail());

        UserProfile saved = userProfileRepository.save(profile);
        log.info("User profile updated: userId={}", saved.getId());
        return UserProfileDto.from(saved);
    }
}
