package de.tda.repository.application;

import de.tda.repository.application.port.GitRepositoryPersistencePort;
import de.tda.repository.domain.exception.GitRepositoryNotFoundException;
import de.tda.repository.domain.model.GitRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class GetGitRepositoryUseCaseTest {

    private GitRepositoryPersistencePort persistencePort;
    private GetGitRepositoryUseCase useCase;

    @BeforeEach
    void setUp() {
        persistencePort = mock(GitRepositoryPersistencePort.class);
        useCase = new GetGitRepositoryUseCase(persistencePort);
    }

    @Test
    void shouldReturnRepositoryWhenItExists() {
        UUID id = UUID.randomUUID();
        Instant now = Instant.now();

        GitRepository repository = new GitRepository(
                id,
                "https://github.com/example/project.git",
                "Project",
                "main",
                now,
                now
        );

        when(persistencePort.findById(id))
                .thenReturn(Optional.of(repository));

        GitRepository result = useCase.getById(id);

        assertThat(result).isSameAs(repository);
        verify(persistencePort).findById(id);
    }

    @Test
    void shouldThrowExceptionWhenRepositoryDoesNotExist() {
        UUID id = UUID.randomUUID();

        when(persistencePort.findById(id))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.getById(id))
                .isInstanceOf(GitRepositoryNotFoundException.class)
                .hasMessage("Repository not found with ID: " + id);

        verify(persistencePort).findById(id);
    }
}
