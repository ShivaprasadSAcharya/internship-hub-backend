package com.internshiphub.service;

import com.internshiphub.dto.RequestDtos.*;
import com.internshiphub.entity.LeaveRequest;
import com.internshiphub.enums.LeaveStatus;
import com.internshiphub.repository.LeaveRequestRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class LeaveService {

    private final LeaveRequestRepository repo;

    public LeaveService(LeaveRequestRepository repo) {
        this.repo = repo;
    }

    public List<LeaveRequest> getMyLeaves(UUID userId) {
        return repo.findByUserIdOrderByCreatedAtDesc(userId);
    }

    public List<LeaveRequest> getAllLeaves() {
        return repo.findAllByOrderByCreatedAtDesc();
    }

    @Transactional
    public LeaveRequest createLeave(UUID userId, LeaveCreateRequest req) {
        LeaveRequest leave = LeaveRequest.builder()
                .userId(userId)
                .leaveDate(LocalDate.parse(req.getLeaveDate()))
                .leaveType(req.getLeaveType())
                .reason(req.getReason())
                .status(LeaveStatus.pending)
                .createdAt(OffsetDateTime.now())
                .build();
        return repo.save(leave);
    }

    @Transactional
    public LeaveRequest reviewLeave(UUID reviewerId, UUID leaveId, LeaveReviewRequest req) {
        LeaveRequest leave = repo.findById(leaveId)
                .orElseThrow(() -> new IllegalArgumentException("Leave request not found."));
        leave.setStatus(req.getStatus());
        leave.setReviewedBy(reviewerId);
        leave.setReviewedAt(OffsetDateTime.now());
        return repo.save(leave);
    }

    @Transactional
    public void deleteLeave(UUID userId, UUID leaveId) {
        LeaveRequest leave = repo.findById(leaveId)
                .orElseThrow(() -> new IllegalArgumentException("Leave not found."));
        if (!leave.getUserId().equals(userId))
            throw new SecurityException("Not authorized.");
        repo.delete(leave);
    }
}
