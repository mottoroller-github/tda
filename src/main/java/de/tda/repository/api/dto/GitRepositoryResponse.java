package de.tda.repository.api.dto;

import de.tda.repository.domain.model.GitRepository;

import java.time.Instant;
import java.util.UUID;

public record GitRepositoryResponse(
        UUID id,
        String cloneUrl,
        String displayName,
        String defaultBranch,
        Instant createdAt,
        Instant updatedAt
) {

    public static GitRepositoryResponse from(
            GitRepository repository
    ) {
        return new GitRepositoryResponse(
                repository.getId(),
                repository.getCloneUrl(),
                repository.getDisplayName(),
                repository.getDefaultBranch(),
                repository.getCreatedAt(),
                repository.getUpdatedAt()
        );
    }
}
