package de.tda.repository.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "repository_revision")
public class GitRepositoryRevisionEntity {

    @Id
    private UUID id;

    @Column(name = "repository_id", nullable = false)
    private UUID repositoryId;

    @Column(name = "commit_hash", nullable = false)
    private String commitHash;

    @Column(name = "branch_name", nullable = false)
    private String branchName;

    @Column(name = "indexed_at", nullable = false)
    private Instant indexedAt;

    protected GitRepositoryRevisionEntity() {
    }

    public GitRepositoryRevisionEntity(
            UUID id,
            UUID repositoryId,
            String commitHash,
            String branchName,
            Instant indexedAt
    ) {
        this.id = id;
        this.repositoryId = repositoryId;
        this.commitHash = commitHash;
        this.branchName = branchName;
        this.indexedAt = indexedAt;
    }

    public UUID getId() {
        return id;
    }

    public UUID getRepositoryId() {
        return repositoryId;
    }

    public String getCommitHash() {
        return commitHash;
    }

    public String getBranchName() {
        return branchName;
    }

    public Instant getIndexedAt() {
        return indexedAt;
    }
}
