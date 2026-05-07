package com.internshiphub.service;

import com.internshiphub.dto.RequestDtos.ProfileUpdateRequest;
import com.internshiphub.entity.Profile;
import com.internshiphub.entity.StudentProfile;
import com.internshiphub.entity.UserRole;
import com.internshiphub.enums.AppRole;
import com.internshiphub.repository.ProfileRepository;
import com.internshiphub.repository.StudentProfileRepository;
import com.internshiphub.repository.UserRoleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class ProfileService {

    private final ProfileRepository profileRepo;
    private final UserRoleRepository roleRepo;
    private final StudentProfileRepository studentProfileRepo;

    public ProfileService(ProfileRepository profileRepo,
                          UserRoleRepository roleRepo,
                          StudentProfileRepository studentProfileRepo) {
        this.profileRepo = profileRepo;
        this.roleRepo = roleRepo;
        this.studentProfileRepo = studentProfileRepo;
    }

    public Profile getProfile(UUID userId) {
        return profileRepo.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Profile not found."));
    }

    public List<Profile> getAllProfiles() {
        return profileRepo.findAll();
    }

    @Transactional
    public Profile updateProfile(UUID userId, ProfileUpdateRequest req) {
        Profile profile = profileRepo.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Profile not found."));

        if (req.getFullName() != null) profile.setFullName(req.getFullName());
        if (req.getPhone() != null) profile.setPhone(req.getPhone());
        if (req.getDateOfBirth() != null) profile.setDateOfBirth(LocalDate.parse(req.getDateOfBirth()));
        if (req.getBio() != null) profile.setBio(req.getBio());
        if (req.getAvatarUrl() != null) profile.setAvatarUrl(req.getAvatarUrl());
        if (req.getLinkedinUrl() != null) profile.setLinkedinUrl(req.getLinkedinUrl());
        if (req.getResumeUrl() != null) profile.setResumeUrl(req.getResumeUrl());
        profile.setUpdatedAt(OffsetDateTime.now());

        return profileRepo.save(profile);
    }

    public Optional<StudentProfile> getStudentProfile(UUID userId) {
        return studentProfileRepo.findByUserId(userId);
    }

    public Optional<UserRole> getUserRole(UUID userId) {
        return roleRepo.findByUserId(userId);
    }

    @Transactional
    public UserRole updateUserRole(UUID userId, AppRole newRole) {
        UserRole role = roleRepo.findByUserId(userId)
                .orElseGet(() -> UserRole.builder().userId(userId).build());
        role.setRole(newRole);
        return roleRepo.save(role);
    }
}
