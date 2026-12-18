package de.tda.review.application.port;

import de.tda.review.domain.model.ReviewFinding;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ReviewFindingPersistencePort {

    ReviewFinding save(ReviewFinding finding);

    List<ReviewFinding> saveAll(List<ReviewFinding> findings);

    Optional<ReviewFinding> findById(UUID id);

    List<ReviewFinding> findAllByReviewSessionId(UUID reviewSessionId);

    List<ReviewFinding> findAllByRevisionId(UUID revisionId);
}
