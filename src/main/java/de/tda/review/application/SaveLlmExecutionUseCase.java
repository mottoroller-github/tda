package de.tda.review.application;

import de.tda.review.application.port.LlmExecutionPersistencePort;
import de.tda.review.application.port.ReviewSessionPersistencePort;
import de.tda.review.domain.exception.ReviewSessionNotFoundException;
import de.tda.review.domain.model.LlmExecution;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SaveLlmExecutionUseCase {

    private final LlmExecutionPersistencePort llmExecutionPersistencePort;
    private final ReviewSessionPersistencePort reviewSessionPersistencePort;

    public SaveLlmExecutionUseCase(
            LlmExecutionPersistencePort llmExecutionPersistencePort,
            ReviewSessionPersistencePort reviewSessionPersistencePort
    ) {
        this.llmExecutionPersistencePort = llmExecutionPersistencePort;
        this.reviewSessionPersistencePort = reviewSessionPersistencePort;
    }

    @Transactional
    public LlmExecution execute(LlmExecution execution) {
        reviewSessionPersistencePort.findById(execution.reviewSessionId())
                .orElseThrow(() ->
                        new ReviewSessionNotFoundException(execution.reviewSessionId()));

        return llmExecutionPersistencePort.save(execution);
    }
}
