package de.tda.review.application.port;

import de.tda.review.domain.model.LlmExecution;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LlmExecutionPersistencePort {

    LlmExecution save(LlmExecution execution);

    Optional<LlmExecution> findById(UUID id);

    List<LlmExecution> findAllByReviewSessionId(UUID reviewSessionId);
}
