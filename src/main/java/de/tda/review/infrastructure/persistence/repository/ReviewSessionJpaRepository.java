package de.tda.review.infrastructure.persistence.repository;

import de.tda.review.infrastructure.persistence.entity.ReviewSessionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ReviewSessionJpaRepository
        extends JpaRepository<ReviewSessionEntity, UUID> {
}
