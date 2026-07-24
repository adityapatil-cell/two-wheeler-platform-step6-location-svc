package com.twowheeler.platform.controller.user;

import com.twowheeler.platform.dto.user.*;
import com.twowheeler.platform.service.user.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@Tag(name = "Users", description = "User profile management")
@SecurityRequirement(name = "bearerAuth")
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    @PreAuthorize("hasAnyRole('CUSTOMER','GARAGE_STAFF','TOW_DRIVER','PLATFORM_ADMIN')")
    @Operation(summary = "Get current user profile")
    public ResponseEntity<UserProfileDto> getMyProfile(
            @RequestHeader("X-User-Id") String userId) {
        return ResponseEntity.ok(userService.getProfileByUserId(UUID.fromString(userId)));
    }

    @PutMapping("/me")
    @PreAuthorize("hasAnyRole('CUSTOMER','GARAGE_STAFF')")
    @Operation(summary = "Update current user profile")
    public ResponseEntity<UserProfileDto> updateMyProfile(
            @RequestHeader("X-User-Id") String userId,
            @Valid @RequestBody UpdateUserProfileRequest request) {
        return ResponseEntity.ok(userService.updateProfile(UUID.fromString(userId), request));
    }

    // Internal endpoint — called by gateway after Cognito registration
    @PostMapping("/internal/create")
    @Operation(summary = "Create user profile — internal use after Cognito registration")
    public ResponseEntity<UserProfileDto> createProfile(
            @Valid @RequestBody CreateUserProfileRequest request) {
        return ResponseEntity.ok(userService.createProfile(request));
    }
}
