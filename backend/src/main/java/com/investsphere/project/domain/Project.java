package com.investsphere.project.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity @Table(name="projects")
public class Project {
    @Id private UUID id;
    @Column(name="owner_id", nullable=false) private UUID ownerId;
    @Column(nullable=false,length=180) private String title;
    @Column(nullable=false,length=600) private String summary;
    @Column(nullable=false,columnDefinition="text") private String description;
    @Column(nullable=false,length=60) private String category;
    @Column(name="target_amount",nullable=false,precision=19,scale=4) private BigDecimal targetAmount;
    @Column(nullable=false,length=3) private String currency;
    @Enumerated(EnumType.STRING) @Column(nullable=false,length=30) private ProjectStatus status;
    @Column(name="sharia_review_status",nullable=false,length=30) private String shariaReviewStatus;
    @Column(name="created_at",nullable=false) private Instant createdAt;
    protected Project() {}
    public Project(UUID ownerId,String title,String summary,String description,String category,BigDecimal targetAmount,String currency) {
        this.id=UUID.randomUUID();this.ownerId=ownerId;this.title=title;this.summary=summary;this.description=description;this.category=category;
        this.targetAmount=targetAmount;this.currency=currency;this.status=ProjectStatus.DRAFT;this.shariaReviewStatus="NOT_REVIEWED";this.createdAt=Instant.now();
    }
    public void submitForReview() {
        if (status != ProjectStatus.DRAFT && status != ProjectStatus.REJECTED)
            throw new IllegalStateException("Only draft or rejected projects can be submitted");
        status = ProjectStatus.SUBMITTED;
    }
    public void recordShariaDecision(boolean approved) {
        if (status != ProjectStatus.SUBMITTED && status != ProjectStatus.UNDER_REVIEW)
            throw new IllegalStateException("Project is not awaiting Sharia review");
        shariaReviewStatus = approved ? "APPROVED" : "REJECTED";
        status = approved ? ProjectStatus.APPROVED : ProjectStatus.REJECTED;
    }
    public void publish() {
        if (status != ProjectStatus.APPROVED || !"APPROVED".equals(shariaReviewStatus))
            throw new IllegalStateException("Only Sharia-approved projects can be published");
        status = ProjectStatus.PUBLISHED;
    }
    public UUID getId(){return id;} public UUID getOwnerId(){return ownerId;} public String getTitle(){return title;} public String getSummary(){return summary;}
    public String getDescription(){return description;} public String getCategory(){return category;} public BigDecimal getTargetAmount(){return targetAmount;}
    public String getCurrency(){return currency;} public ProjectStatus getStatus(){return status;} public String getShariaReviewStatus(){return shariaReviewStatus;} public Instant getCreatedAt(){return createdAt;}
}
