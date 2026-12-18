package de.tda.review.infrastructure.persistence.mapper;

import de.tda.review.domain.model.LlmExecution;
import de.tda.review.infrastructure.persistence.entity.LlmExecutionEntity;
import org.springframework.stereotype.Component;

@Component
public class LlmExecutionMapper {

    public LlmExecutionEntity toEntity(LlmExecution execution) {
        return new LlmExecutionEntity(
                execution.id(),
                execution.reviewSessionId(),
                execution.provider(),
                execution.modelName(),
                execution.modelVersion(),
                execution.promptVersion(),
                execution.systemPrompt(),
                execution.userPrompt(),
                execution.response(),
                execution.inputTokens(),
                execution.outputTokens(),
                execution.cachedInputTokens(),
                execution.estimatedCost(),
                execution.durationMillis(),
                execution.status(),
                execution.errorCode(),
                execution.errorMessage(),
                execution.finishReason(),
                execution.requestId(),
                execution.startedAt(),
                execution.completedAt()
        );
    }

    public LlmExecution toDomain(LlmExecutionEntity entity) {
        return new LlmExecution(
                entity.getId(),
                entity.getReviewSessionId(),
                entity.getProvider(),
                entity.getModelName(),
                entity.getModelVersion(),
                entity.getPromptVersion(),
                entity.getSystemPrompt(),
                entity.getUserPrompt(),
                entity.getResponse(),
                entity.getInputTokens(),
                entity.getOutputTokens(),
                entity.getCachedInputTokens(),
                entity.getEstimatedCost(),
                entity.getDurationMillis(),
                entity.getStatus(),
                entity.getErrorCode(),
                entity.getErrorMessage(),
                entity.getFinishReason(),
                entity.getRequestId(),
                entity.getStartedAt(),
                entity.getCompletedAt()
        );
    }
}
