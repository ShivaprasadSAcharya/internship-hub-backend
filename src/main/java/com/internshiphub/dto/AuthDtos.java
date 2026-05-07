package com.internshiphub.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

public class AuthDtos {

    @Data
    public static class RegisterRequest {
        @NotBlank @Email
        private String email;

        @NotBlank @Size(min = 6, message = "Password must be at least 6 characters")
        private String password;

        @NotBlank
        private String fullName;

        private String phone;
        private String dateOfBirth; // "YYYY-MM-DD"
    }

    @Data
    public static class LoginRequest {
        @NotBlank @Email
        private String email;

        @NotBlank
        private String password;
    }

    @Data
    public static class AuthResponse {
        private String token;
        private String userId;
        private String email;
        private String fullName;
        private String role;
        private String studentStatus;

        public AuthResponse(String token, String userId, String email,
                            String fullName, String role, String studentStatus) {
            this.token = token;
            this.userId = userId;
            this.email = email;
            this.fullName = fullName;
            this.role = role;
            this.studentStatus = studentStatus;
        }
    }
}
