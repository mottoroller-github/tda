package de.tda.review.application;

import de.tda.review.application.port.ReviewFindingPersistencePort;
import de.tda.review.application.port.ReviewSessionPersistencePort;
import de.tda.review.domain.exception.ReviewSessionNotFoundException;
import de.tda.review.domain.model.ReviewFinding;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class GetReviewFindingsUseCase {

    private final ReviewFindingPersistencePort reviewFindingPersistencePort;
    private final ReviewSessionPersistencePort reviewSessionPersistencePort;

    public GetReviewFindingsUseCase(
            ReviewFindingPersistencePort reviewFindingPersistencePort,
            ReviewSessionPersistencePort reviewSessionPersistencePort
    ) {
        this.reviewFindingPersistencePort = reviewFindingPersistencePort;
        this.reviewSessionPersistencePort = reviewSessionPersistencePort;
    }

    public List<ReviewFinding> findByReviewSessionId(UUID reviewSessionId) {
        reviewSessionPersistencePort.findById(reviewSessionId)
                .orElseThrow(() ->
                        new ReviewSessionNotFoundException(reviewSessionId));

        return reviewFindingPersistencePort
                .findAllByReviewSessionId(reviewSessionId);
    }

    public List<ReviewFinding> findByRevisionId(UUID revisionId) {
        return reviewFindingPersistencePort.findAllByRevisionId(revisionId);
    }
}
