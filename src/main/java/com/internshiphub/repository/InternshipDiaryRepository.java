package com.internshiphub.repository;

import com.internshiphub.entity.InternshipDiary;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
public interface InternshipDiaryRepository extends JpaRepository<InternshipDiary, UUID> {
    List<InternshipDiary> findByUserIdOrderByEntryDateDesc(UUID userId);
    long countByUserId(UUID userId);
    List<InternshipDiary> findAllByOrderByEntryDateDesc();
}
