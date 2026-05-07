package com.internshiphub.controller;

import com.internshiphub.dto.ApiResponse;
import com.internshiphub.dto.RequestDtos.BatchRequest;
import com.internshiphub.entity.Batch;
import com.internshiphub.service.BatchService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/batches")
public class BatchController {

    private final BatchService batchService;

    public BatchController(BatchService batchService) {
        this.batchService = batchService;
    }

    /** GET /api/batches — all authenticated users can view batches */
    @GetMapping
    public ResponseEntity<ApiResponse<List<Batch>>> getAllBatches() {
        return ResponseEntity.ok(ApiResponse.ok(batchService.getAllBatches()));
    }

    /** GET /api/batches/{id} */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Batch>> getBatch(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.ok(batchService.getBatch(id)));
    }

    /** GET /api/batches/{id}/student-count (admin / faculty) */
    @GetMapping("/{id}/student-count")
    @PreAuthorize("hasAnyRole('ADMIN','FACULTY')")
    public ResponseEntity<ApiResponse<Map<String, Long>>> getStudentCount(@PathVariable UUID id) {
        long count = batchService.getStudentCountForBatch(id);
        return ResponseEntity.ok(ApiResponse.ok(Map.of("count", count)));
    }

    /** POST /api/batches — admin only */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Batch>> createBatch(@Valid @RequestBody BatchRequest req) {
        return ResponseEntity.ok(ApiResponse.ok("Batch created", batchService.createBatch(req)));
    }

    /** PUT /api/batches/{id} — admin only */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Batch>> updateBatch(
            @PathVariable UUID id,
            @RequestBody BatchRequest req) {
        return ResponseEntity.ok(ApiResponse.ok("Batch updated", batchService.updateBatch(id, req)));
    }

    /** DELETE /api/batches/{id} — admin only */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteBatch(@PathVariable UUID id) {
        batchService.deleteBatch(id);
        return ResponseEntity.ok(ApiResponse.ok("Batch deleted", null));
    }
}
