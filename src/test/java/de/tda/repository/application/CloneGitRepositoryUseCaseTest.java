package de.tda.repository.application;

import de.tda.repository.application.port.GitOperationsPort;
import de.tda.repository.application.port.GitRepositoryPersistencePort;
import de.tda.repository.domain.exception.GitRepositoryNotFoundException;
import de.tda.repository.domain.model.GitRepository;
import de.tda.shared.config.RepositoryStorageProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class CloneGitRepositoryUseCaseTest {

    private GitRepositoryPersistencePort repositoryPersistencePort;
    private GitOperationsPort gitOperationsPort;
    private RepositoryStorageProperties storageProperties;
    private CloneGitRepositoryUseCase useCase;

    @TempDir
    Path tempDirectory;

    @BeforeEach
    void setUp() {
        repositoryPersistencePort = mock(GitRepositoryPersistencePort.class);
        gitOperationsPort = mock(GitOperationsPort.class);

        storageProperties = new RepositoryStorageProperties();
        storageProperties.setRepositoryDirectory(
                tempDirectory.resolve("repositories")
        );

        useCase = new CloneGitRepositoryUseCase(
                repositoryPersistencePort,
                gitOperationsPort,
                storageProperties
        );
    }

    @Test
    void shouldCloneRepositoryWhenRepositoryExists() throws Exception {

        UUID repositoryId = UUID.randomUUID();
        String cloneUrl =
                "https://github.com/mottoroller-github/tda-test-repository.git";

        Path storageRoot = storageProperties
                .getRepositoryDirectory()
                .toAbsolutePath()
                .normalize();

        Path targetDirectory = storageRoot
                .resolve(repositoryId.toString())
                .normalize();

        GitRepository repository = mock(GitRepository.class);

        when(repositoryPersistencePort.findById(repositoryId))
                .thenReturn(Optional.of(repository));

        when(repository.getCloneUrl())
                .thenReturn(cloneUrl);

        when(gitOperationsPort.cloneRepository(cloneUrl, targetDirectory))
                .thenReturn(targetDirectory);

        Path result = useCase.execute(repositoryId);

        assertThat(result).isEqualTo(targetDirectory);

        assertThat(storageRoot)
                .exists()
                .isDirectory();

        verify(repositoryPersistencePort)
                .findById(repositoryId);

        verify(gitOperationsPort)
                .cloneRepository(cloneUrl, targetDirectory);
    }

    @Test
    void shouldThrowExceptionWhenRepositoryDoesNotExist() {

        UUID repositoryId = UUID.randomUUID();

        when(repositoryPersistencePort.findById(repositoryId))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() ->
                useCase.execute(repositoryId)
        )
                .isInstanceOf(GitRepositoryNotFoundException.class);

        verify(repositoryPersistencePort)
                .findById(repositoryId);

        verifyNoInteractions(gitOperationsPort);
    }
}
