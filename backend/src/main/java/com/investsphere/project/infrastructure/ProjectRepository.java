package com.investsphere.project.infrastructure;

import com.investsphere.project.domain.Project;
import com.investsphere.project.domain.ProjectStatus;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProjectRepository extends JpaRepository<Project, UUID> {
    List<Project> findByStatusOrderByCreatedAtDesc(ProjectStatus status);
    List<Project> findByOwnerIdOrderByCreatedAtDesc(UUID ownerId);
}
