package com.investsphere.sharia.api;

import com.investsphere.project.domain.Project;
import com.investsphere.project.infrastructure.ProjectRepository;
import com.investsphere.sharia.domain.ShariaProjectReview;
import com.investsphere.sharia.infrastructure.ShariaProjectReviewRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1/sharia/projects")
public class ShariaReviewController {
    private final ProjectRepository projects;
    private final ShariaProjectReviewRepository reviews;
    public ShariaReviewController(ProjectRepository projects, ShariaProjectReviewRepository reviews) {
        this.projects = projects; this.reviews = reviews;
    }

    @PostMapping("/{projectId}/reviews")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('SHARIA_SCHOLAR','SUPER_ADMIN')")
    @Transactional
    public ReviewResponse review(@PathVariable UUID projectId, @Valid @RequestBody ReviewRequest request,
                                 @AuthenticationPrincipal Jwt jwt) {
        Project project = projects.findById(projectId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        boolean approved = request.decision().equals("APPROVED");
        try { project.recordShariaDecision(approved); }
        catch (IllegalStateException exception) { throw new ResponseStatusException(HttpStatus.CONFLICT, exception.getMessage()); }
        ShariaProjectReview review = reviews.save(new ShariaProjectReview(projectId,
            UUID.fromString(jwt.getClaimAsString("uid")), request.decision(), request.rationale(), request.standardReference()));
        return ReviewResponse.from(review);
    }

    @GetMapping("/{projectId}/reviews")
    @PreAuthorize("hasAnyRole('SHARIA_SCHOLAR','ADMIN','SUPER_ADMIN','AUDITOR')")
    public List<ReviewResponse> history(@PathVariable UUID projectId) {
        if (!projects.existsById(projectId)) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        return reviews.findByProjectIdOrderByCreatedAtDesc(projectId).stream().map(ReviewResponse::from).toList();
    }

    public record ReviewRequest(@NotBlank @Pattern(regexp = "APPROVED|REJECTED") String decision,
                                @NotBlank @Size(min = 20, max = 5000) String rationale,
                                @NotBlank @Size(max = 120) String standardReference) {}
    public record ReviewResponse(String id, String projectId, String reviewerId, String decision,
                                 String rationale, String standardReference, String createdAt) {
        static ReviewResponse from(ShariaProjectReview review) {
            return new ReviewResponse(review.getId().toString(), review.getProjectId().toString(), review.getReviewerId().toString(),
                review.getDecision(), review.getRationale(), review.getStandardReference(), review.getCreatedAt().toString());
        }
    }
}
