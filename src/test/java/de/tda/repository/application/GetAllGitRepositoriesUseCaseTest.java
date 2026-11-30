package de.tda.repository.application;

import de.tda.repository.application.port.GitRepositoryPersistencePort;
import de.tda.repository.domain.model.GitRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class GetAllGitRepositoriesUseCaseTest {

    private GitRepositoryPersistencePort persistencePort;
    private GetAllGitRepositoriesUseCase useCase;

    @BeforeEach
    void setUp() {
        persistencePort = mock(GitRepositoryPersistencePort.class);
        useCase = new GetAllGitRepositoriesUseCase(persistencePort);
    }

    @Test
    void shouldReturnAllRepositories() {
        Instant now = Instant.now();

        GitRepository repository1 = new GitRepository(
                UUID.randomUUID(),
                "https://github.com/example/project-one.git",
                "Project One",
                "main",
                now,
                now
        );

        GitRepository repository2 = new GitRepository(
                UUID.randomUUID(),
                "https://github.com/example/project-two.git",
                "Project Two",
                "develop",
                now,
                now
        );

        List<GitRepository> repositories = List.of(repository1, repository2);

        when(persistencePort.findAll()).thenReturn(repositories);

        List<GitRepository> result = useCase.getAll();

        assertThat(result)
                .containsExactly(repository1, repository2);

        verify(persistencePort).findAll();
    }

    @Test
    void shouldReturnEmptyListWhenNoRepositoriesExist() {
        when(persistencePort.findAll()).thenReturn(List.of());

        List<GitRepository> result = useCase.getAll();

        assertThat(result).isEmpty();

        verify(persistencePort).findAll();
    }
}
