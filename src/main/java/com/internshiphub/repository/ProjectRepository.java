package com.internshiphub.repository;

import com.internshiphub.entity.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
public interface ProjectRepository extends JpaRepository<Project, UUID> {
    List<Project> findByLeadId(UUID leadId);

    @Query("SELECT p FROM Project p WHERE p.leadId = :userId OR " +
           "EXISTS (SELECT pm FROM ProjectMember pm WHERE pm.projectId = p.id AND pm.userId = :userId)")
    List<Project> findAccessibleProjects(UUID userId);
}
