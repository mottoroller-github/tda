package de.tda.repository.application;

import de.tda.repository.application.port.GitOperationsPort;
import de.tda.repository.application.port.GitRepositoryPersistencePort;
import de.tda.repository.domain.exception.GitRepositoryNotFoundException;
import de.tda.repository.domain.model.GitRepository;
import de.tda.shared.config.RepositoryStorageProperties;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

@Service
public class CloneGitRepositoryUseCase {

    private final GitRepositoryPersistencePort repositoryPersistencePort;
    private final GitOperationsPort gitOperationsPort;
    private final RepositoryStorageProperties storageProperties;

    public CloneGitRepositoryUseCase(
            GitRepositoryPersistencePort repositoryPersistencePort,
            GitOperationsPort gitOperationsPort,
            RepositoryStorageProperties storageProperties) {
        this.repositoryPersistencePort = repositoryPersistencePort;
        this.gitOperationsPort = gitOperationsPort;
        this.storageProperties = storageProperties;
    }

    @Transactional(readOnly = true)
    public Path execute(UUID repositoryId) {

        GitRepository repository = repositoryPersistencePort
                .findById(repositoryId)
                .orElseThrow(() ->
                        new GitRepositoryNotFoundException(repositoryId));

        Path storageRoot = storageProperties
                .getRepositoryDirectory()
                .toAbsolutePath()
                .normalize();

        Path targetDirectory = storageRoot
                .resolve(repositoryId.toString())
                .normalize();

        if (!targetDirectory.startsWith(storageRoot)) {
            throw new IllegalStateException(
                    "Repository target directory is outside storage root");
        }

        try {
            Files.createDirectories(storageRoot);
        } catch (IOException e) {
            throw new IllegalStateException(
                    "Could not create repository storage directory", e);
        }

        if (Files.exists(targetDirectory)) {
            if (gitOperationsPort.isRepository(targetDirectory)) {
                return targetDirectory;
            }

            throw new IllegalStateException(
                    "Target directory exists but is not a valid Git repository: "
                            + targetDirectory
            );
        }

        return gitOperationsPort.cloneRepository(
                repository.getCloneUrl(),
                targetDirectory
        );
    }
}
