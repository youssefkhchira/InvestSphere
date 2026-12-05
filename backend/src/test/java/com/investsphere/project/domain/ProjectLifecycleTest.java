package com.investsphere.project.domain;

import static org.junit.jupiter.api.Assertions.*;
import java.math.BigDecimal;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class ProjectLifecycleTest {
    private Project draft() {
        return new Project(UUID.randomUUID(), "Solar cooperative", "Community solar project",
            "A project description with sufficient details.", "RENEWABLE_ENERGY", new BigDecimal("100000.00"), "TND");
    }

    @Test
    void projectCannotBePublishedBeforeShariaApproval() {
        Project project = draft();
        assertThrows(IllegalStateException.class, project::publish);
    }

    @Test
    void projectCanBePublishedOnlyAfterSubmissionAndShariaApproval() {
        Project project = draft();
        project.submitForReview();
        project.recordShariaDecision(true);
        project.publish();
        assertEquals(ProjectStatus.PUBLISHED, project.getStatus());
        assertEquals("APPROVED", project.getShariaReviewStatus());
    }

    @Test
    void rejectedProjectCannotBePublished() {
        Project project = draft();
        project.submitForReview();
        project.recordShariaDecision(false);
        assertThrows(IllegalStateException.class, project::publish);
        assertEquals(ProjectStatus.REJECTED, project.getStatus());
    }
}
