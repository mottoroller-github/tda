package de.tda.review.infrastructure.persistence.entity;

import de.tda.review.domain.model.ReviewSession.Scope;
import de.tda.review.domain.model.ReviewSession.Status;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "review_session")
public class ReviewSessionEntity {

    @Id
    private UUID id;

    @Column(name = "repository_id", nullable = false)
    private UUID repositoryId;

    @Column(name = "revision_id", nullable = false)
    private UUID revisionId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Status status;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private Scope scope;

    @Column(name = "analysis_version", length = 100)
    private String analysisVersion;

    @Column(name = "model_provider", length = 100)
    private String modelProvider;

    @Column(name = "model_name", length = 150)
    private String modelName;

    @Column(name = "prompt_version", length = 100)
    private String promptVersion;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "started_at")
    private Instant startedAt;

    @Column(name = "completed_at")
    private Instant completedAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Column(name = "error_code", length = 100)
    private String errorCode;

    @Column(name = "error_message")
    private String errorMessage;

    protected ReviewSessionEntity() {
    }

    public ReviewSessionEntity(
            UUID id,
            UUID repositoryId,
            UUID revisionId,
            Status status,
            Scope scope,
            String analysisVersion,
            String modelProvider,
            String modelName,
            String promptVersion,
            Instant createdAt,
            Instant startedAt,
            Instant completedAt,
            Instant updatedAt,
            String errorCode,
            String errorMessage
    ) {
        this.id = id;
        this.repositoryId = repositoryId;
        this.revisionId = revisionId;
        this.status = status;
        this.scope = scope;
        this.analysisVersion = analysisVersion;
        this.modelProvider = modelProvider;
        this.modelName = modelName;
        this.promptVersion = promptVersion;
        this.createdAt = createdAt;
        this.startedAt = startedAt;
        this.completedAt = completedAt;
        this.updatedAt = updatedAt;
        this.errorCode = errorCode;
        this.errorMessage = errorMessage;
    }

    public UUID getId() { return id; }
    public UUID getRepositoryId() { return repositoryId; }
    public UUID getRevisionId() { return revisionId; }
    public Status getStatus() { return status; }
    public Scope getScope() { return scope; }
    public String getAnalysisVersion() { return analysisVersion; }
    public String getModelProvider() { return modelProvider; }
    public String getModelName() { return modelName; }
    public String getPromptVersion() { return promptVersion; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getStartedAt() { return startedAt; }
    public Instant getCompletedAt() { return completedAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public String getErrorCode() { return errorCode; }
    public String getErrorMessage() { return errorMessage; }
}
