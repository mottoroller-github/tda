package de.tda.repository.domain.exception;

import java.util.UUID;

public class GitRepositoryNotFoundException extends RuntimeException {

    public GitRepositoryNotFoundException(UUID id) {
        super("Repository not found with ID: " + id);
    }
}
