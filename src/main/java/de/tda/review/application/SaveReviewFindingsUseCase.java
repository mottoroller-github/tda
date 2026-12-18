package de.tda.review.application;

import de.tda.review.application.port.ReviewFindingPersistencePort;
import de.tda.review.application.port.ReviewSessionPersistencePort;
import de.tda.review.domain.exception.ReviewSessionNotFoundException;
import de.tda.review.domain.model.ReviewFinding;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SaveReviewFindingsUseCase {

    private final ReviewFindingPersistencePort reviewFindingPersistencePort;
    private final ReviewSessionPersistencePort reviewSessionPersistencePort;

    public SaveReviewFindingsUseCase(
            ReviewFindingPersistencePort reviewFindingPersistencePort,
            ReviewSessionPersistencePort reviewSessionPersistencePort
    ) {
        this.reviewFindingPersistencePort = reviewFindingPersistencePort;
        this.reviewSessionPersistencePort = reviewSessionPersistencePort;
    }

    @Transactional
    public ReviewFinding execute(ReviewFinding finding) {
        validateReviewSession(finding);
        return reviewFindingPersistencePort.save(finding);
    }

    @Transactional
    public List<ReviewFinding> executeAll(List<ReviewFinding> findings) {
        if (findings == null || findings.isEmpty()) {
            return List.of();
        }

        findings.forEach(this::validateReviewSession);

        return reviewFindingPersistencePort.saveAll(findings);
    }

    private void validateReviewSession(ReviewFinding finding) {
        reviewSessionPersistencePort.findById(finding.reviewSessionId())
                .orElseThrow(() ->
                        new ReviewSessionNotFoundException(finding.reviewSessionId()));
    }
}
