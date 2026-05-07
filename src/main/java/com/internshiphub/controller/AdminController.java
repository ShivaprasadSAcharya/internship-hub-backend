package com.internshiphub.controller;

import com.internshiphub.dto.ApiResponse;
import com.internshiphub.dto.RequestDtos.StudentApprovalRequest;
import com.internshiphub.entity.StudentProfile;
import com.internshiphub.service.AdminService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    /** GET /api/admin/stats — dashboard statistics */
    @GetMapping("/stats")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getDashboardStats() {
        return ResponseEntity.ok(ApiResponse.ok(adminService.getDashboardStats()));
    }

    /** GET /api/admin/students/pending — students awaiting approval */
    @GetMapping("/students/pending")
    public ResponseEntity<ApiResponse<List<StudentProfile>>> getPendingStudents() {
        return ResponseEntity.ok(ApiResponse.ok(adminService.getPendingStudents()));
    }

    /** GET /api/admin/students — all students */
    @GetMapping("/students")
    public ResponseEntity<ApiResponse<List<StudentProfile>>> getAllStudents() {
        return ResponseEntity.ok(ApiResponse.ok(adminService.getAllStudents()));
    }

    /** PATCH /api/admin/students/{userId}/review — approve/reject a student */
    @PatchMapping("/students/{userId}/review")
    public ResponseEntity<ApiResponse<StudentProfile>> reviewStudent(
            @PathVariable UUID userId,
            @RequestBody StudentApprovalRequest req) {
        return ResponseEntity.ok(ApiResponse.ok("Student status updated",
                adminService.reviewStudent(userId, req)));
    }

    /** DELETE /api/admin/students/{userId} — remove a student */
    @DeleteMapping("/students/{userId}")
    public ResponseEntity<ApiResponse<Void>> deleteStudent(@PathVariable UUID userId) {
        adminService.deleteStudent(userId);
        return ResponseEntity.ok(ApiResponse.ok("Student deleted", null));
    }
}
