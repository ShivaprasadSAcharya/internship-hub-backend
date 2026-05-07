package com.internshiphub.service;

import com.internshiphub.dto.AuthDtos.*;
import com.internshiphub.entity.Profile;
import com.internshiphub.entity.StudentProfile;
import com.internshiphub.entity.UserRole;
import com.internshiphub.enums.AppRole;
import com.internshiphub.enums.StudentStatus;
import com.internshiphub.repository.ProfileRepository;
import com.internshiphub.repository.StudentProfileRepository;
import com.internshiphub.repository.UserRoleRepository;
import com.internshiphub.security.JwtUtil;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

@Service
public class AuthService {

    private final ProfileRepository profileRepo;
    private final UserRoleRepository roleRepo;
    private final StudentProfileRepository studentProfileRepo;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    // We store a hashed password in the profile's bio field as a placeholder.
    // In production you'd have a separate `auth_users` table or use Supabase Auth.
    // This implementation uses a local `user_credentials` approach via an in-memory
    // store backed by the profiles table (email + passwordHash).
    // For a clean solution we embed passwordHash in a separate table. Here we use
    // a lightweight approach: store hash in the `bio` field with a prefix.
    // NOTE: To properly replace Supabase Auth, create a `user_credentials` table
    // (see README). This service demonstrates the full JWT-based flow.

    private static final String PASSWORD_PREFIX = "PWD_HASH::";

    public AuthService(ProfileRepository profileRepo,
                       UserRoleRepository roleRepo,
                       StudentProfileRepository studentProfileRepo,
                       PasswordEncoder passwordEncoder,
                       JwtUtil jwtUtil) {
        this.profileRepo = profileRepo;
        this.roleRepo = roleRepo;
        this.studentProfileRepo = studentProfileRepo;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        // Check if email already exists
        if (profileRepo.findByEmail(request.getEmail()).isPresent()) {
            throw new IllegalArgumentException("Email is already registered. Please login instead.");
        }

        UUID userId = UUID.randomUUID();
        String passwordHash = passwordEncoder.encode(request.getPassword());

        // Create profile (use bio to store passwordHash for simplicity)
        Profile profile = Profile.builder()
                .id(userId)
                .fullName(request.getFullName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .dateOfBirth(request.getDateOfBirth() != null
                        ? LocalDate.parse(request.getDateOfBirth()) : null)
                .bio(PASSWORD_PREFIX + passwordHash)   // store hash here
                .createdAt(OffsetDateTime.now())
                .updatedAt(OffsetDateTime.now())
                .build();
        profileRepo.save(profile);

        // Assign student role
        UserRole role = UserRole.builder()
                .userId(userId)
                .role(AppRole.student)
                .build();
        roleRepo.save(role);

        // Create student profile with generated ID
        String year = String.valueOf(LocalDate.now().getYear()).substring(2);
        long seq = studentProfileRepo.count() + 1;
        String studentId = "FEST01" + year + String.format("%03d", seq);

        StudentProfile sp = StudentProfile.builder()
                .userId(userId)
                .studentId(studentId)
                .status(StudentStatus.pending)
                .createdAt(OffsetDateTime.now())
                .updatedAt(OffsetDateTime.now())
                .build();
        studentProfileRepo.save(sp);

        String token = jwtUtil.generateToken(userId, AppRole.student.name());
        return new AuthResponse(token, userId.toString(), request.getEmail(),
                request.getFullName(), "student", "pending");
    }

    public AuthResponse login(LoginRequest request) {
        Profile profile = profileRepo.findByEmail(request.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("Invalid email or password."));

        // Extract stored hash
        String bio = profile.getBio();
        if (bio == null || !bio.startsWith(PASSWORD_PREFIX)) {
            throw new IllegalArgumentException("Invalid email or password.");
        }
        String storedHash = bio.substring(PASSWORD_PREFIX.length());

        if (!passwordEncoder.matches(request.getPassword(), storedHash)) {
            throw new IllegalArgumentException("Invalid email or password.");
        }

        UUID userId = profile.getId();
        UserRole roleEntity = roleRepo.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Role not found."));
        String role = roleEntity.getRole().name();

        String studentStatus = null;
        if (AppRole.student.name().equals(role)) {
            StudentProfile sp = studentProfileRepo.findByUserId(userId).orElse(null);
            if (sp != null) studentStatus = sp.getStatus().name();
        }

        String token = jwtUtil.generateToken(userId, role);
        return new AuthResponse(token, userId.toString(), profile.getEmail(),
                profile.getFullName(), role, studentStatus);
    }
}
