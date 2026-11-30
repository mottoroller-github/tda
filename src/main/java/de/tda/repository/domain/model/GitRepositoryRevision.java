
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
        this.id = Objects.requireNonNull(id);
        this.repositoryId = Objects.requireNonNull(repositoryId);
        this.commitHash = Objects.requireNonNull(commitHash);
        this.branchName = Objects.requireNonNull(branchName);

        if (branchName.isBlank()) {
            throw new IllegalArgumentException(
                    "Branch name must not be blank"
            );
        }

        this.indexedAt = Objects.requireNonNull(indexedAt);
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
