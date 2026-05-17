package com.internshiphub.repository;

import com.internshiphub.entity.StudentProfile;
import com.internshiphub.enums.StudentStatus;
import com.internshiphub.enums.AppRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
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

    @Query("SELECT sp FROM StudentProfile sp, UserRole ur WHERE ur.userId = sp.userId AND sp.status = :status AND ur.role = :role")
    List<StudentProfile> findByStatusAndRole(@Param("status") StudentStatus status, @Param("role") AppRole role);
}
