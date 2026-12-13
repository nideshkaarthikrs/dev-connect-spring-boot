package com.devconnect.DevConnect.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.*;

@Entity
@Table(name = "projects")
public class Project {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "project_id", insertable = false)
    private Long projectId;

    @Column(name = "project_title", nullable = false)
    private String projectTitle;

    @Column(name = "description", nullable = false)
    private String description;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "project_tech_stack",                      // join table name
            joinColumns = @JoinColumn(name = "project_id"),   // FK pointing to this entity
            inverseJoinColumns = @JoinColumn(name = "skill_id") // FK pointing to the other entity
    )
    private List<Skill> techStack = new ArrayList<>();

    @Column(name = "owner_id")
    private Long ownerId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id",    // foreign key column in the projects table
            nullable = false,
            insertable = false, updatable = false) // ownerId above writes this column
    private Developer owner;

    @Column(name = "github_url")
    private String githubUrl;

    // Memberships (developer + role) of this project; the FK lives on ProjectMember.project
    @OneToMany(mappedBy = "project", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JsonIgnore
    private List<ProjectMember> members = new ArrayList<>();

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public Project(Long projectId, String projectTitle, String description, List<Skill> techStack, Long ownerId, String githubUrl, List<ProjectMember> members) {
        this.projectId = projectId;
        this.projectTitle = projectTitle;
        this.description = description;
        this.techStack = techStack != null ? techStack : new ArrayList<>();
        this.ownerId = ownerId;
        this.githubUrl = githubUrl;
        this.members = members != null ? members : new ArrayList<>();
        this.createdAt = LocalDateTime.now();
        this.updatedAt = this.createdAt;
    }

    public Project() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = this.createdAt;
    }

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = this.createdAt;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public Long getProjectId() {
        return projectId;
    }

    public void setProjectId(Long projectId) {
        this.projectId = projectId;
    }

    public String getProjectTitle() {
        return projectTitle;
    }

    public void setProjectTitle(String projectTitle) {
        this.projectTitle = projectTitle;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<Skill> getTechStack() {
        return techStack;
    }

    public void setTechStack(List<Skill> techStack) {
        this.techStack = techStack != null ? techStack : new ArrayList<>();
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    public void setGithubUrl(String githubUrl) {
        this.githubUrl = githubUrl;
    }

    public List<ProjectMember> getMembers() {
        return members;
    }

    public void setMembers(List<ProjectMember> members) {
        this.members = members != null ? members : new ArrayList<>();
    }

    public void addMember(ProjectMember member) {
        if (member == null) {
            return;
        }
        if (this.members == null) {
            this.members = new ArrayList<>();
        }
        member.setProject(this);
        this.members.add(member);
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
