package de.tda.repository.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "repository")
public class GitRepositoryEntity {

    @Id
    private UUID id;

    @Column(name = "clone_url", nullable = false)
    private String cloneUrl;

    @Column(name = "display_name", nullable = false)
    private String displayName;

    @Column(name = "default_branch", nullable = false)
    private String defaultBranch;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected GitRepositoryEntity() {
    }

    public GitRepositoryEntity(
            UUID id,
            String cloneUrl,
            String displayName,
            String defaultBranch,
            Instant createdAt,
            Instant updatedAt
    ) {
        this.id = id;
        this.cloneUrl = cloneUrl;
        this.displayName = displayName;
        this.defaultBranch = defaultBranch;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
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
