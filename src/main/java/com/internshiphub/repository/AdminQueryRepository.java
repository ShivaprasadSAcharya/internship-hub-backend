package com.internshiphub.repository;

import com.internshiphub.entity.AdminQuery;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
public interface AdminQueryRepository extends JpaRepository<AdminQuery, UUID> {
    List<AdminQuery> findByUserIdOrderByCreatedAtDesc(UUID userId);
    List<AdminQuery> findAllByOrderByCreatedAtDesc();
    long countByIsResolved(Boolean isResolved);
}
