package de.tda.review.domain.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public record LlmExecution(
        UUID id,
        UUID reviewSessionId,
        String provider,
        String modelName,
        String modelVersion,
        String promptVersion,
        String systemPrompt,
        String userPrompt,
        String response,
        Integer inputTokens,
        Integer outputTokens,
        Integer cachedInputTokens,
        BigDecimal estimatedCost,
        Long durationMillis,
        Status status,
        String errorCode,
        String errorMessage,
        String finishReason,
        String requestId,
        Instant startedAt,
        Instant completedAt
) {

    public LlmExecution {
        Objects.requireNonNull(id, "Execution ID must not be null");
        Objects.requireNonNull(reviewSessionId, "Review session ID must not be null");
        Objects.requireNonNull(provider, "Provider must not be null");
        Objects.requireNonNull(modelName, "Model name must not be null");
        Objects.requireNonNull(status, "Status must not be null");
        Objects.requireNonNull(startedAt, "Started at must not be null");

        if (provider.isBlank() || modelName.isBlank()) {
            throw new IllegalArgumentException("Provider and model name must not be blank");
        }

        if (inputTokens != null && inputTokens < 0
                || outputTokens != null && outputTokens < 0
                || cachedInputTokens != null && cachedInputTokens < 0) {
            throw new IllegalArgumentException("Token counts must not be negative");
        }

        if (estimatedCost != null && estimatedCost.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Estimated cost must not be negative");
        }

        if (durationMillis != null && durationMillis < 0) {
            throw new IllegalArgumentException("Duration must not be negative");
        }

        if (completedAt != null && completedAt.isBefore(startedAt)) {
            throw new IllegalArgumentException("Completion must not be before start");
        }

        if (status == Status.COMPLETED && completedAt == null) {
            throw new IllegalArgumentException("Completed execution must have a completion timestamp");
        }

        if (status == Status.FAILED && completedAt == null) {
            throw new IllegalArgumentException("Failed execution must have a completion timestamp");
        }
    }

    public enum Status {
        RUNNING,
        COMPLETED,
        FAILED
    }
}
