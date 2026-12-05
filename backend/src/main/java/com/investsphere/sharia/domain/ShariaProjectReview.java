package com.investsphere.sharia.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "sharia_project_reviews")
public class ShariaProjectReview {
    @Id private UUID id;
    @Column(name = "project_id", nullable = false) private UUID projectId;
    @Column(name = "reviewer_id", nullable = false) private UUID reviewerId;
    @Column(nullable = false, length = 20) private String decision;
    @Column(nullable = false, columnDefinition = "text") private String rationale;
    @Column(name = "standard_reference", nullable = false, length = 120) private String standardReference;
    @Column(name = "created_at", nullable = false) private Instant createdAt;
    protected ShariaProjectReview() {}
    public ShariaProjectReview(UUID projectId, UUID reviewerId, String decision, String rationale, String standardReference) {
        this.id = UUID.randomUUID(); this.projectId = projectId; this.reviewerId = reviewerId;
        this.decision = decision; this.rationale = rationale; this.standardReference = standardReference; this.createdAt = Instant.now();
    }
    public UUID getId() { return id; }
    public UUID getProjectId() { return projectId; }
    public UUID getReviewerId() { return reviewerId; }
    public String getDecision() { return decision; }
    public String getRationale() { return rationale; }
    public String getStandardReference() { return standardReference; }
    public Instant getCreatedAt() { return createdAt; }
}
