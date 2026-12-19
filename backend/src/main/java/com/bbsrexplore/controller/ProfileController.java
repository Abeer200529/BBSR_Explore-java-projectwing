package com.bbsrexplore.controller;

import com.bbsrexplore.dto.ApiResponse;
import com.bbsrexplore.dto.PreferencesRequest;
import com.bbsrexplore.dto.PreferencesResponse;
import com.bbsrexplore.dto.ProfileResponse;
import com.bbsrexplore.dto.UpdateProfileRequest;
import com.bbsrexplore.security.CustomUserDetails;
import com.bbsrexplore.service.ProfileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/users/me")
@Tag(name = "Profile", description = "Profile, preferences and account management for the logged-in user")
public class ProfileController {

    private final ProfileService profileService;

    public ProfileController(ProfileService profileService) {
        this.profileService = profileService;
    }

    @Operation(summary = "Get the logged-in user's profile")
    @GetMapping
    public ResponseEntity<ApiResponse<ProfileResponse>> getProfile(
            @AuthenticationPrincipal CustomUserDetails currentUser) {
        return ResponseEntity.ok(new ApiResponse<>(true, "Profile retrieved successfully",
                profileService.getProfile(currentUser.getUserId())));
    }

    @Operation(summary = "Update the logged-in user's profile")
    @PutMapping
    public ResponseEntity<ApiResponse<ProfileResponse>> updateProfile(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @Valid @RequestBody UpdateProfileRequest request) {
        return ResponseEntity.ok(new ApiResponse<>(true, "Profile updated successfully",
                profileService.updateProfile(currentUser.getUserId(), request)));
    }

    @Operation(summary = "Get the logged-in user's preferences and privacy settings")
    @GetMapping("/preferences")
    public ResponseEntity<ApiResponse<PreferencesResponse>> getPreferences(
            @AuthenticationPrincipal CustomUserDetails currentUser) {
        return ResponseEntity.ok(new ApiResponse<>(true, "Preferences retrieved successfully",
                profileService.getPreferences(currentUser.getUserId())));
    }

    @Operation(summary = "Update the logged-in user's preferences and privacy settings")
    @PutMapping("/preferences")
    public ResponseEntity<ApiResponse<PreferencesResponse>> updatePreferences(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @Valid @RequestBody PreferencesRequest request) {
        return ResponseEntity.ok(new ApiResponse<>(true, "Preferences updated successfully",
                profileService.updatePreferences(currentUser.getUserId(), request)));
    }

    @Operation(summary = "Deactivate the logged-in user's account")
    @DeleteMapping
    public ResponseEntity<ApiResponse<Void>> deactivateAccount(
            @AuthenticationPrincipal CustomUserDetails currentUser) {
        profileService.deactivateAccount(currentUser.getUserId());
        return ResponseEntity.ok(new ApiResponse<>(true, "Account deactivated successfully", null));
    }
}