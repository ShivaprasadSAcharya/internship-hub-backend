package com.internshiphub.repository;

import com.internshiphub.entity.LeaveRequest;
import com.internshiphub.enums.LeaveStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
public interface LeaveRequestRepository extends JpaRepository<LeaveRequest, UUID> {
    List<LeaveRequest> findByUserIdOrderByCreatedAtDesc(UUID userId);
    List<LeaveRequest> findByStatusOrderByCreatedAtDesc(LeaveStatus status);
    List<LeaveRequest> findAllByOrderByCreatedAtDesc();
    long countByStatus(LeaveStatus status);
    long countByUserId(UUID userId);
}
