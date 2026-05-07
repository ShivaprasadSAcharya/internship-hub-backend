package com.internshiphub.controller;

import com.internshiphub.dto.ApiResponse;
import com.internshiphub.dto.RequestDtos.DiaryRequest;
import com.internshiphub.entity.InternshipDiary;
import com.internshiphub.service.DiaryService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/diary")
public class DiaryController {

    private final DiaryService diaryService;

    public DiaryController(DiaryService diaryService) {
        this.diaryService = diaryService;
    }

    /** GET /api/diary — student's own diary entries */
    @GetMapping
    public ResponseEntity<ApiResponse<List<InternshipDiary>>> getMyDiaries(
            @AuthenticationPrincipal UUID userId) {
        return ResponseEntity.ok(ApiResponse.ok(diaryService.getMyDiaries(userId)));
    }

    /** GET /api/diary/all — all diary entries (admin / faculty) */
    @GetMapping("/all")
    @PreAuthorize("hasAnyRole('ADMIN','FACULTY')")
    public ResponseEntity<ApiResponse<List<InternshipDiary>>> getAllDiaries() {
        return ResponseEntity.ok(ApiResponse.ok(diaryService.getAllDiaries()));
    }

    /** POST /api/diary — create diary entry */
    @PostMapping
    public ResponseEntity<ApiResponse<InternshipDiary>> createEntry(
            @AuthenticationPrincipal UUID userId,
            @Valid @RequestBody DiaryRequest req) {
        return ResponseEntity.ok(ApiResponse.ok("Diary entry created",
                diaryService.createEntry(userId, req)));
    }

    /** PUT /api/diary/{id} — update diary entry */
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<InternshipDiary>> updateEntry(
            @AuthenticationPrincipal UUID userId,
            @PathVariable UUID id,
            @Valid @RequestBody DiaryRequest req) {
        return ResponseEntity.ok(ApiResponse.ok("Diary entry updated",
                diaryService.updateEntry(userId, id, req)));
    }

    /** DELETE /api/diary/{id} — delete diary entry */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteEntry(
            @AuthenticationPrincipal UUID userId,
            @PathVariable UUID id) {
        diaryService.deleteEntry(userId, id);
        return ResponseEntity.ok(ApiResponse.ok("Diary entry deleted", null));
    }
}
