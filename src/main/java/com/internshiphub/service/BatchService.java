package com.internshiphub.service;

import com.internshiphub.dto.RequestDtos.BatchRequest;
import com.internshiphub.entity.Batch;
import com.internshiphub.repository.BatchRepository;
import com.internshiphub.repository.StudentProfileRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class BatchService {

    private final BatchRepository batchRepo;
    private final StudentProfileRepository studentProfileRepo;

    public BatchService(BatchRepository batchRepo, StudentProfileRepository studentProfileRepo) {
        this.batchRepo = batchRepo;
        this.studentProfileRepo = studentProfileRepo;
    }

    public List<Batch> getAllBatches() {
        return batchRepo.findAll();
    }

    public Batch getBatch(UUID id) {
        return batchRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Batch not found."));
    }

    public long getStudentCountForBatch(UUID batchId) {
        return studentProfileRepo.findByBatchId(batchId).size();
    }

    @Transactional
    public Batch createBatch(BatchRequest req) {
        Batch batch = Batch.builder()
                .name(req.getName())
                .description(req.getDescription())
                .courseCode(req.getCourseCode())
                .startDate(LocalDate.parse(req.getStartDate()))
                .endDate(LocalDate.parse(req.getEndDate()))
                .assignedFacultyId(req.getAssignedFacultyId() != null
                        ? UUID.fromString(req.getAssignedFacultyId()) : null)
                .batchStrength(req.getBatchStrength())
                .batchTimings(req.getBatchTimings())
                .createdAt(OffsetDateTime.now())
                .updatedAt(OffsetDateTime.now())
                .build();
        return batchRepo.save(batch);
    }

    @Transactional
    public Batch updateBatch(UUID id, BatchRequest req) {
        Batch batch = batchRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Batch not found."));
        if (req.getName() != null) batch.setName(req.getName());
        if (req.getDescription() != null) batch.setDescription(req.getDescription());
        if (req.getCourseCode() != null) batch.setCourseCode(req.getCourseCode());
        if (req.getStartDate() != null) batch.setStartDate(LocalDate.parse(req.getStartDate()));
        if (req.getEndDate() != null) batch.setEndDate(LocalDate.parse(req.getEndDate()));
        if (req.getAssignedFacultyId() != null)
            batch.setAssignedFacultyId(UUID.fromString(req.getAssignedFacultyId()));
        if (req.getBatchStrength() != null) batch.setBatchStrength(req.getBatchStrength());
        if (req.getBatchTimings() != null) batch.setBatchTimings(req.getBatchTimings());
        batch.setUpdatedAt(OffsetDateTime.now());
        return batchRepo.save(batch);
    }

    @Transactional
    public void deleteBatch(UUID id) {
        batchRepo.deleteById(id);
    }
}
