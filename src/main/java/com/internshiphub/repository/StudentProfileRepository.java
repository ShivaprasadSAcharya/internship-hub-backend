package com.internshiphub.repository;

import com.internshiphub.entity.StudentProfile;
import com.internshiphub.enums.StudentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface StudentProfileRepository extends JpaRepository<StudentProfile, UUID> {
    Optional<StudentProfile> findByUserId(UUID userId);
    List<StudentProfile> findByStatus(StudentStatus status);
    List<StudentProfile> findByBatchId(UUID batchId);
    long countByStatus(StudentStatus status);
}
