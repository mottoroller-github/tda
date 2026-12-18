package de.tda.review.infrastructure.persistence.repository;

import de.tda.review.infrastructure.persistence.entity.ReviewFindingEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ReviewFindingJpaRepository
        extends JpaRepository<ReviewFindingEntity, UUID> {

    List<ReviewFindingEntity> findAllByReviewSessionId(UUID reviewSessionId);

    List<ReviewFindingEntity> findAllByRevisionId(UUID revisionId);
}
