package com.internshiphub.repository;

import com.internshiphub.entity.UserRole;
import com.internshiphub.enums.AppRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRoleRepository extends JpaRepository<UserRole, UUID> {
    Optional<UserRole> findByUserId(UUID userId);
    boolean existsByUserIdAndRole(UUID userId, AppRole role);
    void deleteByUserId(UUID userId);
}
