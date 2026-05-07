package com.internshiphub.controller;

import com.internshiphub.dto.ApiResponse;
import com.internshiphub.dto.RequestDtos.*;
import com.internshiphub.entity.LeaveRequest;
import com.internshiphub.service.LeaveService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/leaves")
public class LeaveController {

    private final LeaveService leaveService;

    public LeaveController(LeaveService leaveService) {
        this.leaveService = leaveService;
    }

    /** GET /api/leaves — student's own leave requests */
    @GetMapping
    public ResponseEntity<ApiResponse<List<LeaveRequest>>> getMyLeaves(
            @AuthenticationPrincipal UUID userId) {
        return ResponseEntity.ok(ApiResponse.ok(leaveService.getMyLeaves(userId)));
    }

    /** GET /api/leaves/all — all leave requests (admin / faculty) */
    @GetMapping("/all")
    @PreAuthorize("hasAnyRole('ADMIN','FACULTY')")
    public ResponseEntity<ApiResponse<List<LeaveRequest>>> getAllLeaves() {
        return ResponseEntity.ok(ApiResponse.ok(leaveService.getAllLeaves()));
    }

    /** POST /api/leaves — create leave request */
    @PostMapping
    public ResponseEntity<ApiResponse<LeaveRequest>> createLeave(
            @AuthenticationPrincipal UUID userId,
            @Valid @RequestBody LeaveCreateRequest req) {
        return ResponseEntity.ok(ApiResponse.ok("Leave request submitted",
                leaveService.createLeave(userId, req)));
    }

    /** PATCH /api/leaves/{id}/review — admin approves/rejects */
    @PatchMapping("/{id}/review")
    @PreAuthorize("hasAnyRole('ADMIN','FACULTY')")
    public ResponseEntity<ApiResponse<LeaveRequest>> reviewLeave(
            @AuthenticationPrincipal UUID userId,
            @PathVariable UUID id,
            @RequestBody LeaveReviewRequest req) {
        return ResponseEntity.ok(ApiResponse.ok("Leave request reviewed",
                leaveService.reviewLeave(userId, id, req)));
    }

    /** DELETE /api/leaves/{id} */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteLeave(
            @AuthenticationPrincipal UUID userId,
            @PathVariable UUID id) {
        leaveService.deleteLeave(userId, id);
        return ResponseEntity.ok(ApiResponse.ok("Leave request deleted", null));
    }
}
