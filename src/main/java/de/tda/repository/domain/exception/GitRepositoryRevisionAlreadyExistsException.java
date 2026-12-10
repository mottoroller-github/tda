package de.tda.repository.domain.exception;

import java.util.UUID;

public class GitRepositoryRevisionAlreadyExistsException extends RuntimeException {

    public GitRepositoryRevisionAlreadyExistsException(
            UUID repositoryId,
            String commitHash
    ) {
        super(
                "Revision with commit hash '%s' already exists for repository '%s'"
                        .formatted(commitHash, repositoryId)
        );
    }
}
