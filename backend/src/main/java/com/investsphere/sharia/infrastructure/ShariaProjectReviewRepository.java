package com.investsphere.sharia.infrastructure;

import com.investsphere.sharia.domain.ShariaProjectReview;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ShariaProjectReviewRepository extends JpaRepository<ShariaProjectReview, UUID> {
    List<ShariaProjectReview> findByProjectIdOrderByCreatedAtDesc(UUID projectId);
}
