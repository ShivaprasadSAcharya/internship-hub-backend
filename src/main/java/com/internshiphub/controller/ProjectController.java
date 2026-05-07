package com.internshiphub.controller;

import com.internshiphub.dto.ApiResponse;
import com.internshiphub.dto.RequestDtos.*;
import com.internshiphub.entity.Project;
import com.internshiphub.entity.ProjectDiary;
import com.internshiphub.entity.ProjectMember;
import com.internshiphub.service.ProjectService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/projects")
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    /** GET /api/projects — current user's accessible projects */
    @GetMapping
    public ResponseEntity<ApiResponse<List<Project>>> getMyProjects(
            @AuthenticationPrincipal UUID userId) {
        return ResponseEntity.ok(ApiResponse.ok(projectService.getMyProjects(userId)));
    }

    /** GET /api/projects/all — all projects (admin / faculty) */
    @GetMapping("/all")
    @PreAuthorize("hasAnyRole('ADMIN','FACULTY')")
    public ResponseEntity<ApiResponse<List<Project>>> getAllProjects() {
        return ResponseEntity.ok(ApiResponse.ok(projectService.getAllProjects()));
    }

    /** GET /api/projects/{id} */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Project>> getProject(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.ok(projectService.getProject(id)));
    }

    /** POST /api/projects */
    @PostMapping
    public ResponseEntity<ApiResponse<Project>> createProject(
            @AuthenticationPrincipal UUID userId,
            @Valid @RequestBody ProjectRequest req) {
        return ResponseEntity.ok(ApiResponse.ok("Project created",
                projectService.createProject(userId, req)));
    }

    /** PUT /api/projects/{id} */
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Project>> updateProject(
            @AuthenticationPrincipal UUID userId,
            @PathVariable UUID id,
            @RequestBody ProjectRequest req) {
        return ResponseEntity.ok(ApiResponse.ok("Project updated",
                projectService.updateProject(userId, id, req)));
    }

    /** GET /api/projects/{id}/members */
    @GetMapping("/{id}/members")
    public ResponseEntity<ApiResponse<List<ProjectMember>>> getMembers(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.ok(projectService.getMembers(id)));
    }

    /** POST /api/projects/{id}/members — add member (lead only) */
    @PostMapping("/{id}/members")
    public ResponseEntity<ApiResponse<ProjectMember>> addMember(
            @AuthenticationPrincipal UUID userId,
            @PathVariable UUID id,
            @RequestBody Map<String, String> body) {
        UUID newMemberId = UUID.fromString(body.get("userId"));
        return ResponseEntity.ok(ApiResponse.ok("Member added",
                projectService.addMember(userId, id, newMemberId)));
    }

    /** DELETE /api/projects/{id}/members/{memberId} — remove member (lead only) */
    @DeleteMapping("/{id}/members/{memberId}")
    public ResponseEntity<ApiResponse<Void>> removeMember(
            @AuthenticationPrincipal UUID userId,
            @PathVariable UUID id,
            @PathVariable UUID memberId) {
        projectService.removeMember(userId, id, memberId);
        return ResponseEntity.ok(ApiResponse.ok("Member removed", null));
    }

    /** GET /api/projects/{id}/diary */
    @GetMapping("/{id}/diary")
    public ResponseEntity<ApiResponse<List<ProjectDiary>>> getProjectDiary(
            @AuthenticationPrincipal UUID userId,
            @PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.ok(projectService.getProjectDiary(userId, id)));
    }

    /** POST /api/projects/{id}/diary */
    @PostMapping("/{id}/diary")
    public ResponseEntity<ApiResponse<ProjectDiary>> addDiaryEntry(
            @AuthenticationPrincipal UUID userId,
            @PathVariable UUID id,
            @Valid @RequestBody ProjectDiaryRequest req) {
        return ResponseEntity.ok(ApiResponse.ok("Diary entry added",
                projectService.addDiaryEntry(userId, id, req)));
    }

    /** GET /api/projects/diary/all — admin / faculty */
    @GetMapping("/diary/all")
    @PreAuthorize("hasAnyRole('ADMIN','FACULTY')")
    public ResponseEntity<ApiResponse<List<ProjectDiary>>> getAllDiaries() {
        return ResponseEntity.ok(ApiResponse.ok(projectService.getAllProjectDiaries()));
    }
}
