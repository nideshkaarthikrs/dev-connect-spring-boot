package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    // Derived query: SELECT * FROM projects WHERE owner_id = ?
    public List<Project> findByOwnerId(Long ownerId);

    @Query("SELECT DISTINCT p FROM Project p JOIN p.techStack s WHERE LOWER(s.name)=LOWER(:skillName)")
    public List<Project> getProjectsBySkill(@Param("skillName") String skill);
}
