package com.devconnect.DevConnect.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.HashSet;

import com.devconnect.DevConnect.model.Skill;

@Entity
@Table(name = "developers")
public class Developer {

    @Id // Defining it as a primary key
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Auto incrementing ID while generating ids
    @Column(name = "developer_id", insertable = false)
    private Long developerId;

//    @EmbeddedId
//    private DeveloperPrimaryKey developerPrimaryKey;

    @Column(name = "developer_name", nullable = false)
    private String name;

    @Column(name = "developer_email", nullable = false, unique = true)
    private String email;

    @Column(name = "developer_phone_number", nullable = false, unique = true)
    private String phoneNumber;

    @Column(name = "bio", nullable = false)
    private String bio;

    // Nullable so ddl-auto=update can add the column to a table that already has rows
    @Column(name = "years_of_experience")
    private Double yearsOfExperience;

//    @ElementCollection(fetch = FetchType.LAZY) // For 1NF, we can define a separate table for collections like developer_skills with this functionality in spring without having to create a separate model or a java class
//    @CollectionTable(
//            name="developer_skills",
//            joinColumns = @JoinColumn(name="id", referencedColumnName="developer_id"), // this will become the foreign key of this collection table
//            foreignKey = @ForeignKey(name="developer_skills_developer_fk") // this is not the attribute name, it is just the name of the fk
//    ) // To define the properties of this separate table
//    private List<String> skills;


    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "developer_skills",                        // join table name
            joinColumns = @JoinColumn(name = "developer_id"), // FK pointing to this entity
            inverseJoinColumns = @JoinColumn(name = "skill_id") // FK pointing to the other entity
    )
    private List<Skill> skills = new ArrayList<>();

    @OneToMany(
            mappedBy = "owner",          // "owner" = the field name in Project that owns the FK
            cascade = CascadeType.ALL,   // when Developer is saved/deleted, cascade to projects
            fetch = FetchType.LAZY       // don't load projects unless explicitly accessed
    )
    @JsonIgnore
    private List<Project> ownedProjects = new ArrayList<>();

    // Projects this developer is a member of (with role); the FK lives on ProjectMember.developer
    @OneToMany(mappedBy = "developer", fetch = FetchType.LAZY)
    @JsonIgnore
    private List<ProjectMember> projectsEnrolled = new ArrayList<>();

    @Column(name = "linkedin_url")
    private String linkedInURL;

    @Column(name = "github_url")
    private String gitHubURL;

    @Column(name="created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name="updated_at", nullable = false)
    private LocalDateTime updatedAt;


    @PrePersist // Just at the moment the object is created, this will run
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    @PreUpdate // Runs when an updated operation happens on this table
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public Developer() {} // No arg constructor, required by Spring JPA

    public Developer(Long id, String name, String email, String phoneNumber) {
        this.developerId = id;
        this.name = name;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.createdAt = LocalDateTime.now();
        this.skills = new ArrayList<>();
    }

    public Developer(String name, String email, String phoneNumber) {
        this.name = name;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.createdAt = LocalDateTime.now();
        this.skills = new ArrayList<>();
    }

//    public Developer() {
//        this.createdAt = LocalDateTime.now();
//        this.skills = new ArrayList<>();
//    }


    public Long getDeveloperId() {
        return developerId;
    }

    public void setDeveloperId(Long developerId) {
        this.developerId = developerId;
    }

    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return this.email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhoneNumber() {
        return this.phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getBio() {
        return this.bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public Double getYearsOfExperience() {
        return yearsOfExperience;
    }

    public void setYearsOfExperience(Double yearsOfExperience) {
        this.yearsOfExperience = yearsOfExperience;
    }

    public List<Skill> getSkills() {
        return this.skills;
    }

    public void setSkills(List<Skill> skills) {
        this.skills = (skills != null) ? skills : new ArrayList<>();
    }

    public void addSkills(List<Skill> skills) {
        if (this.skills == null) {
            this.skills = new ArrayList<>();
        }
        if (skills != null) {
            this.skills.addAll(skills);
        }
    }

    public void addSkill(Skill skill) {
        if (this.skills == null) {
            this.skills = new ArrayList<>();
        }
        this.skills.add(skill);
    }

    public String getLinkedInURL() {
        return linkedInURL;
    }

    public void setLinkedInURL(String linkedInURL) {
        this.linkedInURL = linkedInURL;
    }

    public String getGitHubURL() {
        return gitHubURL;
    }

    public void setGitHubURL(String gitHubURL) {
        this.gitHubURL = gitHubURL;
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

    public List<Project> getOwnedProjects() {
        return ownedProjects;
    }

    public List<ProjectMember> getProjectsEnrolled() {
        return projectsEnrolled;
    }

    public void setProjectsEnrolled(List<ProjectMember> projectsEnrolled) {
        this.projectsEnrolled = projectsEnrolled != null ? projectsEnrolled : new ArrayList<>();
    }


    /**
     * Number of distinct projects this developer owns or is a member of.
     * Computed on demand (not a database column). Reads lazy collections,
     * so call it inside a transaction.
     */
    @JsonIgnore
    public int getActiveProjectCount() {
        Set<Long> projectIds = new HashSet<>();
        if (ownedProjects != null) {
            ownedProjects.forEach(p -> projectIds.add(p.getProjectId()));
        }
        if (projectsEnrolled != null) {
            projectsEnrolled.forEach(m -> projectIds.add(m.getProject().getProjectId()));
        }
        return projectIds.size();
    }
}