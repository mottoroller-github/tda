package de.tda.repository.application;

import de.tda.repository.application.port.GitRepositoryRevisionPersistencePort;
import de.tda.repository.domain.exception.GitRepositoryRevisionNotFoundException;
import de.tda.repository.domain.model.GitRepositoryRevision;
import de.tda.repository.domain.valueobject.CommitHash;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GetGitRepositoryRevisionByIdUseCaseTest {

    @Mock
    private GitRepositoryRevisionPersistencePort revisionPersistencePort;

    private GetGitRepositoryRevisionByIdUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new GetGitRepositoryRevisionByIdUseCase(
                revisionPersistencePort
        );
    }

    @Test
    void shouldReturnRevisionWhenFound() {
        UUID revisionId = UUID.randomUUID();
        UUID repositoryId = UUID.randomUUID();

        GitRepositoryRevision revision = new GitRepositoryRevision(
                revisionId,
                repositoryId,
                new CommitHash("a".repeat(40)),
                "main",
                Instant.parse("2026-01-01T10:00:00Z")
        );

        when(revisionPersistencePort.findById(revisionId))
                .thenReturn(Optional.of(revision));

        GitRepositoryRevision result = useCase.getById(revisionId);

        assertThat(result).isEqualTo(revision);
        assertThat(result.getId()).isEqualTo(revisionId);
        assertThat(result.getRepositoryId()).isEqualTo(repositoryId);
        assertThat(result.getBranchName()).isEqualTo("main");
    }

    @Test
    void shouldThrowExceptionWhenRevisionNotFound() {
        UUID revisionId = UUID.randomUUID();

        when(revisionPersistencePort.findById(revisionId))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.getById(revisionId))
                .isInstanceOf(
                        GitRepositoryRevisionNotFoundException.class
                )
                .hasMessage(
                        "Repository revision not found with ID: " + revisionId
                );
    }
}
