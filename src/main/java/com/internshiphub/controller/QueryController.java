package com.internshiphub.controller;

import com.internshiphub.dto.ApiResponse;
import com.internshiphub.dto.RequestDtos.*;
import com.internshiphub.entity.AdminQuery;
import com.internshiphub.service.QueryService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/queries")
public class QueryController {

    private final QueryService queryService;

    public QueryController(QueryService queryService) {
        this.queryService = queryService;
    }

    /** GET /api/queries — student's own queries */
    @GetMapping
    public ResponseEntity<ApiResponse<List<AdminQuery>>> getMyQueries(
            @AuthenticationPrincipal UUID userId) {
        return ResponseEntity.ok(ApiResponse.ok(queryService.getMyQueries(userId)));
    }

    /** GET /api/queries/all — all queries (admin only) */
    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<AdminQuery>>> getAllQueries() {
        return ResponseEntity.ok(ApiResponse.ok(queryService.getAllQueries()));
    }

    /** POST /api/queries — create a query */
    @PostMapping
    public ResponseEntity<ApiResponse<AdminQuery>> createQuery(
            @AuthenticationPrincipal UUID userId,
            @Valid @RequestBody QueryCreateRequest req) {
        return ResponseEntity.ok(ApiResponse.ok("Query submitted",
                queryService.createQuery(userId, req)));
    }

    /** PATCH /api/queries/{id}/resolve — resolve a query (admin) */
    @PatchMapping("/{id}/resolve")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<AdminQuery>> resolveQuery(
            @PathVariable UUID id,
            @RequestBody QueryResolveRequest req) {
        return ResponseEntity.ok(ApiResponse.ok("Query resolved",
                queryService.resolveQuery(id, req)));
    }
}
