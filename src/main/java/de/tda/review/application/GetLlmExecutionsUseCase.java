package de.tda.review.application;

import de.tda.review.application.port.LlmExecutionPersistencePort;
import de.tda.review.application.port.ReviewSessionPersistencePort;
import de.tda.review.domain.exception.ReviewSessionNotFoundException;
import de.tda.review.domain.model.LlmExecution;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class GetLlmExecutionsUseCase {

    private final LlmExecutionPersistencePort llmExecutionPersistencePort;
    private final ReviewSessionPersistencePort reviewSessionPersistencePort;

    public GetLlmExecutionsUseCase(
            LlmExecutionPersistencePort llmExecutionPersistencePort,
            ReviewSessionPersistencePort reviewSessionPersistencePort
    ) {
        this.llmExecutionPersistencePort = llmExecutionPersistencePort;
        this.reviewSessionPersistencePort = reviewSessionPersistencePort;
    }

    @Transactional(readOnly = true)
    public List<LlmExecution> execute(UUID reviewSessionId) {
        reviewSessionPersistencePort.findById(reviewSessionId)
                .orElseThrow(() ->
                        new ReviewSessionNotFoundException(reviewSessionId));

        return llmExecutionPersistencePort
                .findAllByReviewSessionId(reviewSessionId);
    }
}
