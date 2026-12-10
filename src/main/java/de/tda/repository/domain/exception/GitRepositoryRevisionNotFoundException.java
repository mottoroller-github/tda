package de.tda.repository.domain.exception;

import java.util.UUID;

public class GitRepositoryRevisionNotFoundException
        extends RuntimeException {

    public GitRepositoryRevisionNotFoundException(UUID revisionId) {
        super("Repository revision not found with ID: " + revisionId);
    }
}
