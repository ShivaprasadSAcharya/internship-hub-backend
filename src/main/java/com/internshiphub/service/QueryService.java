package com.internshiphub.service;

import com.internshiphub.dto.RequestDtos.*;
import com.internshiphub.entity.AdminQuery;
import com.internshiphub.repository.AdminQueryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class QueryService {

    private final AdminQueryRepository repo;

    public QueryService(AdminQueryRepository repo) {
        this.repo = repo;
    }

    public List<AdminQuery> getMyQueries(UUID userId) {
        return repo.findByUserIdOrderByCreatedAtDesc(userId);
    }

    public List<AdminQuery> getAllQueries() {
        return repo.findAllByOrderByCreatedAtDesc();
    }

    @Transactional
    public AdminQuery createQuery(UUID userId, QueryCreateRequest req) {
        AdminQuery query = AdminQuery.builder()
                .userId(userId)
                .title(req.getTitle())
                .category(req.getCategory())
                .description(req.getDescription())
                .isResolved(false)
                .createdAt(OffsetDateTime.now())
                .build();
        return repo.save(query);
    }

    @Transactional
    public AdminQuery resolveQuery(UUID queryId, QueryResolveRequest req) {
        AdminQuery query = repo.findById(queryId)
                .orElseThrow(() -> new IllegalArgumentException("Query not found."));
        query.setIsResolved(true);
        query.setResolutionComment(req.getResolutionComment());
        query.setResolvedAt(OffsetDateTime.now());
        return repo.save(query);
    }
}
