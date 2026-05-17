package com.internshiphub.entity;
import com.internshiphub.converter.InternshipRoleConverter;
import com.internshiphub.converter.SkillLevelConverter;
import com.internshiphub.converter.StudentStatusConverter;
import jakarta.persistence.Convert;
import com.internshiphub.enums.InternshipRole;
import com.internshiphub.enums.SkillLevel;
import com.internshiphub.enums.StudentStatus;
import jakarta.persistence.*;
import lombok.*;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "student_profiles")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class StudentProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "id")
    private UUID id;

    @Column(name = "user_id", nullable = false, unique = true)
    private UUID userId;

    @Column(name = "student_id", unique = true)
    private String studentId;

    @Column(name = "usn")
    private String usn;

    @Column(name = "college_name")
    private String collegeName;

    @Column(name = "branch")
    private String branch;

    @Enumerated(EnumType.STRING)
    @Column(name = "internship_role")
    private InternshipRole internshipRole;

    @Enumerated(EnumType.STRING)
    @Column(name = "skill_level")
    private SkillLevel skillLevel;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private StudentStatus status;

    @Column(name = "batch_id")
    private UUID batchId;

    @Column(name = "created_at")
    private OffsetDateTime createdAt;

    @Column(name = "updated_at")
    private OffsetDateTime updatedAt;
}
