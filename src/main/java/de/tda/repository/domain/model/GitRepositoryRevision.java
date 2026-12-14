
package de.tda.repository.domain.model;

import de.tda.repository.domain.valueobject.CommitHash;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public class GitRepositoryRevision {

    private final UUID id;
    private final UUID repositoryId;
    private final CommitHash commitHash;
    private final String branchName;
    private final Instant indexedAt;

    public GitRepositoryRevision(
            UUID id,
            UUID repositoryId,
            CommitHash commitHash,
            String branchName,
            Instant indexedAt
    ) {
        this.id = Objects.requireNonNull(id, "Revision ID must not be null");
        this.repositoryId = Objects.requireNonNull(repositoryId, "Repository ID must not be null");
        this.commitHash = Objects.requireNonNull(commitHash, "Commit hash must not be null");
        this.branchName = Objects.requireNonNull(branchName, "Branch name must not be null");

        if (branchName.isBlank()) {
            throw new IllegalArgumentException(
                    "Branch name must not be blank"
            );
        }

        this.indexedAt = Objects.requireNonNull(indexedAt, "Indexed timestamp must not be null");
    }

    public UUID getId() {
        return id;
    }

    public UUID getRepositoryId() {
        return repositoryId;
    }

    public CommitHash getCommitHash() {
        return commitHash;
    }

    public String getBranchName() {
        return branchName;
    }

    public Instant getIndexedAt() {
        return indexedAt;
    }
}
