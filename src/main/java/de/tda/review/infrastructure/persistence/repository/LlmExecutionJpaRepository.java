package de.tda.review.infrastructure.persistence.repository;

import de.tda.review.infrastructure.persistence.entity.LlmExecutionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface LlmExecutionJpaRepository
        extends JpaRepository<LlmExecutionEntity, UUID> {

    List<LlmExecutionEntity> findAllByReviewSessionId(UUID reviewSessionId);
}
