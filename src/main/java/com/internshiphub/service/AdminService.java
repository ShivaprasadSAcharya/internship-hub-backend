package com.internshiphub.service;

import com.internshiphub.dto.RequestDtos.StudentApprovalRequest;
import com.internshiphub.entity.StudentProfile;
import com.internshiphub.enums.LeaveStatus;
import com.internshiphub.enums.StudentStatus;
import com.internshiphub.enums.AppRole;
import com.internshiphub.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class AdminService {

    private final StudentProfileRepository studentProfileRepo;
    private final UserRoleRepository userRoleRepo;
    private final LeaveRequestRepository leaveRepo;
    private final AdminQueryRepository queryRepo;
    private final BatchRepository batchRepo;

    public AdminService(StudentProfileRepository studentProfileRepo,
                        UserRoleRepository userRoleRepo,
                        LeaveRequestRepository leaveRepo,
                        AdminQueryRepository queryRepo,
                        BatchRepository batchRepo) {
        this.studentProfileRepo = studentProfileRepo;
        this.userRoleRepo = userRoleRepo;
        this.leaveRepo = leaveRepo;
        this.queryRepo = queryRepo;
        this.batchRepo = batchRepo;
    }

    public Map<String, Object> getDashboardStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("pendingApprovals", studentProfileRepo.countByStatus(StudentStatus.pending));
        stats.put("totalStudents", studentProfileRepo.countByStatus(StudentStatus.approved));
        stats.put("totalFaculty", userRoleRepo.findAll().stream()
                .filter(r -> r.getRole().name().equals("faculty")).count());
        stats.put("pendingLeaves", leaveRepo.countByStatus(LeaveStatus.pending));
        stats.put("pendingQueries", queryRepo.countByIsResolved(false));
        stats.put("totalBatches", batchRepo.count());
        return stats;
    }

    public List<StudentProfile> getPendingStudents() {
        // Return only profiles with status 'pending' and whose user has AppRole.student
        return studentProfileRepo.findByStatusAndRole(StudentStatus.pending, AppRole.student);
    }

    public List<StudentProfile> getAllStudents() {
        return studentProfileRepo.findAll();
    }

    @Transactional
    public StudentProfile reviewStudent(UUID studentUserId, StudentApprovalRequest req) {
        StudentProfile sp = studentProfileRepo.findByUserId(studentUserId)
                .orElseThrow(() -> new IllegalArgumentException("Student profile not found."));
        sp.setStatus(req.getStatus());
        if (req.getBatchId() != null && req.getStatus() == StudentStatus.approved) {
            sp.setBatchId(UUID.fromString(req.getBatchId()));
        }
        sp.setUpdatedAt(OffsetDateTime.now());
        return studentProfileRepo.save(sp);
    }

    @Transactional
    public void deleteStudent(UUID studentUserId) {
        studentProfileRepo.findByUserId(studentUserId)
                .ifPresent(studentProfileRepo::delete);
        userRoleRepo.deleteByUserId(studentUserId);
        // Profile deletion cascades in DB
    }
}
