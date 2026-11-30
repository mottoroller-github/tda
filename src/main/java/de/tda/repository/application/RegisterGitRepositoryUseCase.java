package de.tda.repository.application;

import de.tda.repository.application.port.GitRepositoryPersistencePort;
import de.tda.repository.domain.exception.GitRepositoryRegistrationException;
import de.tda.repository.domain.model.GitRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URI;
import java.time.Instant;
import java.util.UUID;

@Service
public class RegisterGitRepositoryUseCase {

    private final GitRepositoryPersistencePort persistencePort;

    public RegisterGitRepositoryUseCase(
            GitRepositoryPersistencePort persistencePort
    ) {
        this.persistencePort = persistencePort;
    }

    @Transactional
    public GitRepository register(
            String cloneUrl,
            String displayName,
            String defaultBranch
    ) {
        validateCloneUrl(cloneUrl);
        validateNotBlank(displayName, "Display name must not be blank");
        validateNotBlank(defaultBranch, "Default branch must not be blank");

        Instant now = Instant.now();

        GitRepository repository = new GitRepository(
                UUID.randomUUID(),
                cloneUrl.trim(),
                displayName.trim(),
                defaultBranch.trim(),
                now,
                now
        );

        return persistencePort.save(repository);
    }

    private void validateCloneUrl(String cloneUrl) {
        validateNotBlank(cloneUrl, "Clone URL must not be blank");

        URI uri;

        try {
            uri = URI.create(cloneUrl.trim());
        } catch (IllegalArgumentException exception) {
            throw new GitRepositoryRegistrationException(
                    "Clone URL must be a valid HTTPS URL",
                    exception
            );
        }

        if (!"https".equalsIgnoreCase(uri.getScheme())
                || uri.getHost() == null
                || uri.getUserInfo() != null) {
            throw new GitRepositoryRegistrationException(
                    "Clone URL must be a valid HTTPS URL"
            );
        }
    }

    private void validateNotBlank(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new GitRepositoryRegistrationException(message);
        }
    }
}
