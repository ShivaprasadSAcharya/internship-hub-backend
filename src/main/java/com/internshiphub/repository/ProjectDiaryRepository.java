package com.internshiphub.repository;

import com.internshiphub.entity.ProjectDiary;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
public interface ProjectDiaryRepository extends JpaRepository<ProjectDiary, UUID> {
    List<ProjectDiary> findByProjectIdOrderByEntryDateDesc(UUID projectId);
    List<ProjectDiary> findByUserIdOrderByEntryDateDesc(UUID userId);
    List<ProjectDiary> findAllByOrderByEntryDateDesc();
}
