package com.internshiphub.service;

import com.internshiphub.dto.RequestDtos.DiaryRequest;
import com.internshiphub.entity.InternshipDiary;
import com.internshiphub.repository.InternshipDiaryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class DiaryService {

    private final InternshipDiaryRepository repo;

    public DiaryService(InternshipDiaryRepository repo) {
        this.repo = repo;
    }

    public List<InternshipDiary> getMyDiaries(UUID userId) {
        return repo.findByUserIdOrderByEntryDateDesc(userId);
    }

    // Admin / faculty: all diaries
    public List<InternshipDiary> getAllDiaries() {
        return repo.findAllByOrderByEntryDateDesc();
    }

    @Transactional
    public InternshipDiary createEntry(UUID userId, DiaryRequest req) {
        InternshipDiary entry = InternshipDiary.builder()
                .userId(userId)
                .weekNumber(req.getWeekNumber())
                .entryDate(LocalDate.parse(req.getEntryDate()))
                .workDescription(req.getWorkDescription())
                .hoursWorked(req.getHoursWorked())
                .learningOutcome(req.getLearningOutcome())
                .isLocked(false)
                .createdAt(OffsetDateTime.now())
                .updatedAt(OffsetDateTime.now())
                .build();
        return repo.save(entry);
    }

    @Transactional
    public InternshipDiary updateEntry(UUID userId, UUID entryId, DiaryRequest req) {
        InternshipDiary entry = repo.findById(entryId)
                .orElseThrow(() -> new IllegalArgumentException("Diary entry not found."));
        if (!entry.getUserId().equals(userId))
            throw new SecurityException("Not authorized to update this entry.");
        if (Boolean.TRUE.equals(entry.getIsLocked()))
            throw new IllegalStateException("This diary entry is locked.");

        entry.setWeekNumber(req.getWeekNumber());
        entry.setEntryDate(LocalDate.parse(req.getEntryDate()));
        entry.setWorkDescription(req.getWorkDescription());
        entry.setHoursWorked(req.getHoursWorked());
        entry.setLearningOutcome(req.getLearningOutcome());
        entry.setUpdatedAt(OffsetDateTime.now());
        return repo.save(entry);
    }

    @Transactional
    public void deleteEntry(UUID userId, UUID entryId) {
        InternshipDiary entry = repo.findById(entryId)
                .orElseThrow(() -> new IllegalArgumentException("Diary entry not found."));
        if (!entry.getUserId().equals(userId))
            throw new SecurityException("Not authorized.");
        repo.delete(entry);
    }
}
