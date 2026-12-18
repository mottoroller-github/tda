package de.tda.review.infrastructure.persistence.entity;

import de.tda.review.domain.model.LlmExecution.Status;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "llm_execution")
public class LlmExecutionEntity {

    @Id
    private UUID id;

    @Column(name = "review_session_id", nullable = false)
    private UUID reviewSessionId;

    @Column(nullable = false, length = 100)
    private String provider;

    @Column(name = "model_name", nullable = false, length = 150)
    private String modelName;

    @Column(name = "model_version", length = 150)
    private String modelVersion;

    @Column(name = "prompt_version", length = 100)
    private String promptVersion;

    @Column(name = "system_prompt")
    private String systemPrompt;

    @Column(name = "user_prompt")
    private String userPrompt;

    @Column
    private String response;

    @Column(name = "input_tokens")
    private Integer inputTokens;

    @Column(name = "output_tokens")
    private Integer outputTokens;

    @Column(name = "cached_input_tokens")
    private Integer cachedInputTokens;

    @Column(name = "estimated_cost", precision = 15, scale = 8)
    private BigDecimal estimatedCost;

    @Column(name = "duration_millis")
    private Long durationMillis;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Status status;

    @Column(name = "error_code", length = 100)
    private String errorCode;

    @Column(name = "error_message")
    private String errorMessage;

    @Column(name = "finish_reason", length = 100)
    private String finishReason;

    @Column(name = "request_id", length = 255)
    private String requestId;

    @Column(name = "started_at", nullable = false)
    private Instant startedAt;

    @Column(name = "completed_at")
    private Instant completedAt;

    protected LlmExecutionEntity() {
    }

    public LlmExecutionEntity(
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
        this.id = id;
        this.reviewSessionId = reviewSessionId;
        this.provider = provider;
        this.modelName = modelName;
        this.modelVersion = modelVersion;
        this.promptVersion = promptVersion;
        this.systemPrompt = systemPrompt;
        this.userPrompt = userPrompt;
        this.response = response;
        this.inputTokens = inputTokens;
        this.outputTokens = outputTokens;
        this.cachedInputTokens = cachedInputTokens;
        this.estimatedCost = estimatedCost;
        this.durationMillis = durationMillis;
        this.status = status;
        this.errorCode = errorCode;
        this.errorMessage = errorMessage;
        this.finishReason = finishReason;
        this.requestId = requestId;
        this.startedAt = startedAt;
        this.completedAt = completedAt;
    }

    public UUID getId() {
        return id;
    }

    public UUID getReviewSessionId() {
        return reviewSessionId;
    }

    public String getProvider() {
        return provider;
    }

    public String getModelName() {
        return modelName;
    }

    public String getModelVersion() {
        return modelVersion;
    }

    public String getPromptVersion() {
        return promptVersion;
    }

    public String getSystemPrompt() {
        return systemPrompt;
    }

    public String getUserPrompt() {
        return userPrompt;
    }

    public String getResponse() {
        return response;
    }

    public Integer getInputTokens() {
        return inputTokens;
    }

    public Integer getOutputTokens() {
        return outputTokens;
    }

    public Integer getCachedInputTokens() {
        return cachedInputTokens;
    }

    public BigDecimal getEstimatedCost() {
        return estimatedCost;
    }

    public Long getDurationMillis() {
        return durationMillis;
    }

    public Status getStatus() {
        return status;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public String getFinishReason() {
        return finishReason;
    }

    public String getRequestId() {
        return requestId;
    }

    public Instant getStartedAt() {
        return startedAt;
    }

    public Instant getCompletedAt() {
        return completedAt;
    }
}
