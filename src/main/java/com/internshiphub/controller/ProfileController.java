package com.internshiphub.controller;

import com.internshiphub.dto.ApiResponse;
import com.internshiphub.dto.RequestDtos.*;
import com.internshiphub.entity.Profile;
import com.internshiphub.entity.StudentProfile;
import com.internshiphub.entity.UserRole;
import com.internshiphub.enums.AppRole;
import com.internshiphub.service.ProfileService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api")
public class ProfileController {

    private final ProfileService profileService;

    public ProfileController(ProfileService profileService) {
        this.profileService = profileService;
    }

    /** GET /api/profile — returns logged-in user's profile */
    @GetMapping("/profile")
    public ResponseEntity<ApiResponse<Profile>> getMyProfile(
            @AuthenticationPrincipal UUID userId) {
        return ResponseEntity.ok(ApiResponse.ok(profileService.getProfile(userId)));
    }

    /** PUT /api/profile — update own profile */
    @PutMapping("/profile")
    public ResponseEntity<ApiResponse<Profile>> updateMyProfile(
            @AuthenticationPrincipal UUID userId,
            @RequestBody ProfileUpdateRequest req) {
        return ResponseEntity.ok(ApiResponse.ok("Profile updated",
                profileService.updateProfile(userId, req)));
    }

    /** GET /api/profile/student — student profile for logged-in student */
    @GetMapping("/profile/student")
    public ResponseEntity<ApiResponse<StudentProfile>> getMyStudentProfile(
            @AuthenticationPrincipal UUID userId) {
        StudentProfile sp = profileService.getStudentProfile(userId)
                .orElseThrow(() -> new IllegalArgumentException("Student profile not found."));
        return ResponseEntity.ok(ApiResponse.ok(sp));
    }

    /** GET /api/profiles — all profiles (admin / faculty) */
    @GetMapping("/profiles")
    @PreAuthorize("hasAnyRole('ADMIN','FACULTY')")
    public ResponseEntity<ApiResponse<List<Profile>>> getAllProfiles() {
        return ResponseEntity.ok(ApiResponse.ok(profileService.getAllProfiles()));
    }

    /** GET /api/profiles/{userId} — specific profile (admin / faculty) */
    @GetMapping("/profiles/{userId}")
    @PreAuthorize("hasAnyRole('ADMIN','FACULTY')")
    public ResponseEntity<ApiResponse<Profile>> getProfile(@PathVariable UUID userId) {
        return ResponseEntity.ok(ApiResponse.ok(profileService.getProfile(userId)));
    }

    /** PATCH /api/admin/users/{userId}/role — change user role (admin only) */
    @PatchMapping("/admin/users/{userId}/role")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<UserRole>> updateRole(
            @PathVariable UUID userId,
            @RequestBody RoleUpdateRequest req) {
        return ResponseEntity.ok(ApiResponse.ok("Role updated",
                profileService.updateUserRole(userId, req.getRole())));
    }
}
