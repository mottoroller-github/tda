package de.tda.review.domain.model;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public record ReviewSession(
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

    public ReviewSession {
        Objects.requireNonNull(id, "Review session ID must not be null");
        Objects.requireNonNull(repositoryId, "Repository ID must not be null");
        Objects.requireNonNull(revisionId, "Revision ID must not be null");
        Objects.requireNonNull(status, "Status must not be null");
        Objects.requireNonNull(scope, "Scope must not be null");
        Objects.requireNonNull(createdAt, "Created at must not be null");
        Objects.requireNonNull(updatedAt, "Updated at must not be null");

        if (startedAt != null && startedAt.isBefore(createdAt)) {
            throw new IllegalArgumentException("Started at must not be before created at");
        }

        Instant completionReference = startedAt != null ? startedAt : createdAt;

        if (completedAt != null && completedAt.isBefore(completionReference)) {
            throw new IllegalArgumentException("Completed at must not be before started at");
        }

        if (status == Status.RUNNING && startedAt == null) {
            throw new IllegalArgumentException("Running session must have a start timestamp");
        }

        if ((status == Status.COMPLETED || status == Status.FAILED)
                && (startedAt == null || completedAt == null)) {
            throw new IllegalArgumentException(
                    "Completed or failed session must have start and completion timestamps"
            );
        }

        if ((status == Status.QUEUED || status == Status.RUNNING)
                && completedAt != null) {
            throw new IllegalArgumentException(
                    "Queued or running session must not have a completion timestamp"
            );
        }

        if (status == Status.CANCELLED && completedAt == null) {
            throw new IllegalArgumentException(
                    "Cancelled session must have a completion timestamp"
            );
        }

        if (errorMessage != null && errorMessage.isBlank()) {
            throw new IllegalArgumentException("Error message must not be blank");
        }
    }

    public enum Status {
        QUEUED,
        RUNNING,
        COMPLETED,
        FAILED,
        CANCELLED
    }

    public enum Scope {
        WHOLE_REPOSITORY,
        PACKAGE,
        FILE
    }
}
