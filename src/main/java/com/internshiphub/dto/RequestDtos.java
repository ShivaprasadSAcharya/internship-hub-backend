package com.internshiphub.dto;

import com.internshiphub.enums.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

public class RequestDtos {

    // ---- Internship Diary ----
    @Data
    public static class DiaryRequest {
        @NotNull
        private Integer weekNumber;
        @NotBlank
        private String entryDate; // "YYYY-MM-DD"
        @NotBlank
        private String workDescription;
        @NotNull
        private BigDecimal hoursWorked;
        private String learningOutcome;
    }

    // ---- Leave Request ----
    @Data
    public static class LeaveCreateRequest {
        @NotBlank
        private String leaveDate; // "YYYY-MM-DD"
        @NotNull
        private LeaveType leaveType;
        @NotBlank
        private String reason;
    }

    @Data
    public static class LeaveReviewRequest {
        @NotNull
        private LeaveStatus status; // approved | rejected
    }

    // ---- Admin Query ----
    @Data
    public static class QueryCreateRequest {
        @NotBlank
        private String title;
        @NotNull
        private QueryCategory category;
        @NotBlank
        private String description;
    }

    @Data
    public static class QueryResolveRequest {
        private String resolutionComment;
    }

    // ---- Batch ----
    @Data
    public static class BatchRequest {
        @NotBlank
        private String name;
        private String description;
        @NotBlank
        private String courseCode;
        @NotBlank
        private String startDate;
        @NotBlank
        private String endDate;
        private String assignedFacultyId;
        private Integer batchStrength;
        private String batchTimings;
    }

    // ---- Student Approval ----
    @Data
    public static class StudentApprovalRequest {
        @NotNull
        private StudentStatus status;
        private String batchId;
    }

    // ---- Project ----
    @Data
    public static class ProjectRequest {
        @NotBlank
        private String name;
        private String description;
    }

    @Data
    public static class ProjectDiaryRequest {
        @NotBlank
        private String entryDate;
        @NotBlank
        private String workDescription;
    }

    // ---- Profile Update ----
    @Data
    public static class ProfileUpdateRequest {
        private String fullName;
        private String phone;
        private String dateOfBirth;
        private String bio;
        private String avatarUrl;
        private String linkedinUrl;
        private String resumeUrl;
    }

    // ---- Role Update (admin) ----
    @Data
    public static class RoleUpdateRequest {
        @NotNull
        private AppRole role;
    }
}
