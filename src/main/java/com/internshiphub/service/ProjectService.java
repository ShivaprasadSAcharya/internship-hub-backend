package com.internshiphub.service;

import com.internshiphub.dto.RequestDtos.*;
import com.internshiphub.entity.Project;
import com.internshiphub.entity.ProjectDiary;
import com.internshiphub.entity.ProjectMember;
import com.internshiphub.repository.ProjectDiaryRepository;
import com.internshiphub.repository.ProjectMemberRepository;
import com.internshiphub.repository.ProjectRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class ProjectService {

    private final ProjectRepository projectRepo;
    private final ProjectMemberRepository memberRepo;
    private final ProjectDiaryRepository diaryRepo;

    public ProjectService(ProjectRepository projectRepo,
                          ProjectMemberRepository memberRepo,
                          ProjectDiaryRepository diaryRepo) {
        this.projectRepo = projectRepo;
        this.memberRepo = memberRepo;
        this.diaryRepo = diaryRepo;
    }

    public List<Project> getMyProjects(UUID userId) {
        return projectRepo.findAccessibleProjects(userId);
    }

    public List<Project> getAllProjects() {
        return projectRepo.findAll();
    }

    public Project getProject(UUID projectId) {
        return projectRepo.findById(projectId)
                .orElseThrow(() -> new IllegalArgumentException("Project not found."));
    }

    @Transactional
    public Project createProject(UUID leadId, ProjectRequest req) {
        Project project = Project.builder()
                .name(req.getName())
                .description(req.getDescription())
                .leadId(leadId)
                .createdAt(OffsetDateTime.now())
                .updatedAt(OffsetDateTime.now())
                .build();
        project = projectRepo.save(project);

        // Auto-add lead as member
        ProjectMember leadMember = ProjectMember.builder()
                .projectId(project.getId())
                .userId(leadId)
                .joinedAt(OffsetDateTime.now())
                .build();
        memberRepo.save(leadMember);

        return project;
    }

    @Transactional
    public Project updateProject(UUID userId, UUID projectId, ProjectRequest req) {
        Project project = projectRepo.findById(projectId)
                .orElseThrow(() -> new IllegalArgumentException("Project not found."));
        if (!project.getLeadId().equals(userId))
            throw new SecurityException("Only the project lead can update this project.");
        if (req.getName() != null) project.setName(req.getName());
        if (req.getDescription() != null) project.setDescription(req.getDescription());
        project.setUpdatedAt(OffsetDateTime.now());
        return projectRepo.save(project);
    }

    @Transactional
    public ProjectMember addMember(UUID leadId, UUID projectId, UUID newMemberId) {
        Project project = projectRepo.findById(projectId)
                .orElseThrow(() -> new IllegalArgumentException("Project not found."));
        if (!project.getLeadId().equals(leadId))
            throw new SecurityException("Only the project lead can add members.");
        if (memberRepo.existsByProjectIdAndUserId(projectId, newMemberId))
            throw new IllegalStateException("User is already a member.");

        ProjectMember member = ProjectMember.builder()
                .projectId(projectId)
                .userId(newMemberId)
                .joinedAt(OffsetDateTime.now())
                .build();
        return memberRepo.save(member);
    }

    @Transactional
    public void removeMember(UUID leadId, UUID projectId, UUID memberId) {
        Project project = projectRepo.findById(projectId)
                .orElseThrow(() -> new IllegalArgumentException("Project not found."));
        if (!project.getLeadId().equals(leadId))
            throw new SecurityException("Only the project lead can remove members.");
        ProjectMember member = memberRepo.findByProjectIdAndUserId(projectId, memberId)
                .orElseThrow(() -> new IllegalArgumentException("Member not found."));
        memberRepo.delete(member);
    }

    public List<ProjectMember> getMembers(UUID projectId) {
        return memberRepo.findByProjectId(projectId);
    }

    // Project Diary
    public List<ProjectDiary> getProjectDiary(UUID userId, UUID projectId) {
        // Only members can view
        if (!memberRepo.existsByProjectIdAndUserId(projectId, userId))
            throw new SecurityException("Not a member of this project.");
        return diaryRepo.findByProjectIdOrderByEntryDateDesc(projectId);
    }

    public List<ProjectDiary> getAllProjectDiaries() {
        return diaryRepo.findAllByOrderByEntryDateDesc();
    }

    @Transactional
    public ProjectDiary addDiaryEntry(UUID userId, UUID projectId, ProjectDiaryRequest req) {
        if (!memberRepo.existsByProjectIdAndUserId(projectId, userId))
            throw new SecurityException("Not a member of this project.");

        ProjectDiary entry = ProjectDiary.builder()
                .projectId(projectId)
                .userId(userId)
                .entryDate(LocalDate.parse(req.getEntryDate()))
                .workDescription(req.getWorkDescription())
                .createdAt(OffsetDateTime.now())
                .updatedAt(OffsetDateTime.now())
                .build();
        return diaryRepo.save(entry);
    }
}
