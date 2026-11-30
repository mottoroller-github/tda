package de.tda.repository.domain.exception;

public class GitRepositoryRegistrationException extends RuntimeException {

    public GitRepositoryRegistrationException(String message) {
        super(message);
    }

    public GitRepositoryRegistrationException(
            String message,
            Throwable cause
    ) {
        super(message, cause);
    }
}
