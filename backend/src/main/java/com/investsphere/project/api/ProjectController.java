package com.investsphere.project.api;

import com.investsphere.project.domain.Project;
import com.investsphere.project.domain.ProjectStatus;
import com.investsphere.project.infrastructure.ProjectRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1/projects")
public class ProjectController {
    private final ProjectRepository projects;
    public ProjectController(ProjectRepository projects) { this.projects = projects; }

    @GetMapping
    public List<ProjectResponse> list() {
        return projects.findByStatusOrderByCreatedAtDesc(ProjectStatus.PUBLISHED).stream().map(ProjectResponse::from).toList();
    }

    @GetMapping("/{id}")
    public ProjectResponse get(@PathVariable UUID id) {
        Project project = projects.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (project.getStatus() != ProjectStatus.PUBLISHED) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        return ProjectResponse.from(project);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('PROJECT_OWNER','ADMIN','SUPER_ADMIN')")
    public ProjectResponse create(@Valid @RequestBody CreateProjectRequest request, @AuthenticationPrincipal Jwt jwt) {
        Project project = projects.save(new Project(userId(jwt), request.title(), request.summary(), request.description(),
            request.category(), request.targetAmount(), request.currency().toUpperCase(Locale.ROOT)));
        return ProjectResponse.from(project);
    }

    @GetMapping("/mine")
    @PreAuthorize("hasAnyRole('PROJECT_OWNER','ADMIN','SUPER_ADMIN')")
    public List<ProjectResponse> mine(@AuthenticationPrincipal Jwt jwt) {
        return projects.findByOwnerIdOrderByCreatedAtDesc(userId(jwt)).stream().map(ProjectResponse::from).toList();
    }

    @PostMapping("/{id}/submit")
    @PreAuthorize("hasAnyRole('PROJECT_OWNER','ADMIN','SUPER_ADMIN')")
    @Transactional
    public ProjectResponse submit(@PathVariable UUID id, @AuthenticationPrincipal Jwt jwt) {
        Project project = findOwnedOrAdmin(id, jwt);
        try { project.submitForReview(); }
        catch (IllegalStateException exception) { throw new ResponseStatusException(HttpStatus.CONFLICT, exception.getMessage()); }
        return ProjectResponse.from(project);
    }

    @PostMapping("/{id}/publish")
    @PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN')")
    @Transactional
    public ProjectResponse publish(@PathVariable UUID id) {
        Project project = projects.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        try { project.publish(); }
        catch (IllegalStateException exception) { throw new ResponseStatusException(HttpStatus.CONFLICT, exception.getMessage()); }
        return ProjectResponse.from(project);
    }

    private Project findOwnedOrAdmin(UUID id, Jwt jwt) {
        Project project = projects.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        List<String> roles = jwt.getClaimAsStringList("roles");
        boolean admin = roles != null && (roles.contains("ADMIN") || roles.contains("SUPER_ADMIN"));
        if (!admin && !project.getOwnerId().equals(userId(jwt))) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        return project;
    }
    private UUID userId(Jwt jwt) { return UUID.fromString(jwt.getClaimAsString("uid")); }

    public record CreateProjectRequest(@NotBlank @Size(max = 180) String title,
        @NotBlank @Size(max = 600) String summary, @NotBlank String description,
        @NotBlank @Size(max = 60) String category, @NotNull @DecimalMin("0.0001") BigDecimal targetAmount,
        @NotNull @Pattern(regexp = "[A-Za-z]{3}") String currency) {}
    public record ProjectResponse(String id, String title, String summary, String description, String category,
        String targetAmount, String currency, String status, String shariaReviewStatus) {
        static ProjectResponse from(Project project) {
            return new ProjectResponse(project.getId().toString(), project.getTitle(), project.getSummary(), project.getDescription(),
                project.getCategory(), project.getTargetAmount().toPlainString(), project.getCurrency(), project.getStatus().name(), project.getShariaReviewStatus());
        }
    }
}
