package de.tda.repository.domain.model;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public class GitRepository {

    private final UUID id;
    private final String cloneUrl;
    private final String displayName;
    private final String defaultBranch;
    private final Instant createdAt;
    private final Instant updatedAt;

    public GitRepository(
            UUID id,
            String cloneUrl,
            String displayName,
            String defaultBranch,
            Instant createdAt,
            Instant updatedAt
    ) {
        this.id = Objects.requireNonNull(id, "Repository ID must not be null");
        this.cloneUrl = Objects.requireNonNull(cloneUrl, "Clone URL must not be null");
        this.displayName = Objects.requireNonNull(displayName, "Display name must not be null");
        this.defaultBranch = Objects.requireNonNull(defaultBranch, "Default branch must not be null");
        this.createdAt = Objects.requireNonNull(createdAt, "Creation timestamp must not be null");
        this.updatedAt = Objects.requireNonNull(updatedAt, "Update timestamp must not be null");
    }

    public UUID getId() {
        return id;
    }

    public String getCloneUrl() {
        return cloneUrl;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDefaultBranch() {
        return defaultBranch;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
