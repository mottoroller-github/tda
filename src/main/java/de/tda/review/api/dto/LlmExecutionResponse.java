package de.tda.review.api.dto;

import de.tda.review.domain.model.LlmExecution;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record LlmExecutionResponse(
        UUID id,
        UUID reviewSessionId,
        String provider,
        String modelName,
        String modelVersion,
        String promptVersion,
        String response,
        Integer inputTokens,
        Integer outputTokens,
        Integer cachedInputTokens,
        BigDecimal estimatedCost,
        Long durationMillis,
        String status,
        String errorCode,
        String errorMessage,
        String finishReason,
        String requestId,
        Instant startedAt,
        Instant completedAt
) {

    public static LlmExecutionResponse from(LlmExecution execution) {
        return new LlmExecutionResponse(
                execution.id(),
                execution.reviewSessionId(),
                execution.provider(),
                execution.modelName(),
                execution.modelVersion(),
                execution.promptVersion(),
                execution.response(),
                execution.inputTokens(),
                execution.outputTokens(),
                execution.cachedInputTokens(),
                execution.estimatedCost(),
                execution.durationMillis(),
                execution.status().name(),
                execution.errorCode(),
                execution.errorMessage(),
                execution.finishReason(),
                execution.requestId(),
                execution.startedAt(),
                execution.completedAt()
        );
    }
}
