package de.tda.review.application.port;

import de.tda.review.domain.model.ReviewSession;

import java.util.Optional;
import java.util.UUID;

public interface ReviewSessionPersistencePort {

    ReviewSession save(ReviewSession reviewSession);

    Optional<ReviewSession> findById(UUID id);
}
