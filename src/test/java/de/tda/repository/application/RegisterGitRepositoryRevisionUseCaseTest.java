package de.tda.repository.application;

import de.tda.repository.application.port.GitRepositoryPersistencePort;
import de.tda.repository.application.port.GitRepositoryRevisionPersistencePort;
import de.tda.repository.domain.exception.GitRepositoryNotFoundException;
import de.tda.repository.domain.exception.GitRepositoryRevisionAlreadyExistsException;
import de.tda.repository.domain.model.GitRepositoryRevision;
import de.tda.repository.domain.valueobject.CommitHash;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

class RegisterGitRepositoryRevisionUseCaseTest {

    private GitRepositoryPersistencePort repositoryPersistencePort;
    private GitRepositoryRevisionPersistencePort revisionPersistencePort;

    private RegisterGitRepositoryRevisionUseCase useCase;

    @BeforeEach
    void setUp() {
        repositoryPersistencePort = mock(GitRepositoryPersistencePort.class);
        revisionPersistencePort = mock(GitRepositoryRevisionPersistencePort.class);

        useCase = new RegisterGitRepositoryRevisionUseCase(
                repositoryPersistencePort,
                revisionPersistencePort
        );
    }

    @Test
    void shouldThrowWhenRepositoryDoesNotExist() {
        UUID repositoryId = UUID.randomUUID();
        CommitHash commitHash = new CommitHash(
                "a1b2c3d4e5f6789012345678901234567890abcd"
        );

        when(repositoryPersistencePort.existsById(repositoryId))
                .thenReturn(false);

        assertThatThrownBy(() ->
                useCase.register(repositoryId, commitHash, "main")
        )
                .isInstanceOf(GitRepositoryNotFoundException.class);

        verify(repositoryPersistencePort).existsById(repositoryId);
        verifyNoInteractions(revisionPersistencePort);
    }

    @Test
    void shouldThrowWhenRevisionAlreadyExists() {
        UUID repositoryId = UUID.randomUUID();
        CommitHash commitHash = new CommitHash(
                "b1b2c3d4e5f6789012345678901234567890abcd"
        );

        when(repositoryPersistencePort.existsById(repositoryId))
                .thenReturn(true);

        when(revisionPersistencePort.findByRepositoryIdAndCommitHash(
                repositoryId,
                commitHash.value()
        ))
                .thenReturn(Optional.of(mock(GitRepositoryRevision.class)));

        assertThatThrownBy(() ->
                useCase.register(repositoryId, commitHash, "main")
        )
                .isInstanceOf(
                        GitRepositoryRevisionAlreadyExistsException.class
                );

        verify(revisionPersistencePort, never()).save(any());
    }

    @Test
    void shouldRegisterRevisionSuccessfully() {
        UUID repositoryId = UUID.randomUUID();
        CommitHash commitHash = new CommitHash(
                "c1b2c3d4e5f6789012345678901234567890abcd"
        );
        String branchName = "main";

        when(repositoryPersistencePort.existsById(repositoryId))
                .thenReturn(true);

        when(revisionPersistencePort.findByRepositoryIdAndCommitHash(
                repositoryId,
                commitHash.value()
        ))
                .thenReturn(Optional.empty());

        when(revisionPersistencePort.save(any(GitRepositoryRevision.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        GitRepositoryRevision result = useCase.register(
                repositoryId,
                commitHash,
                branchName
        );

        assertThat(result).isNotNull();
        assertThat(result.getId()).isNotNull();
        assertThat(result.getRepositoryId()).isEqualTo(repositoryId);
        assertThat(result.getCommitHash()).isEqualTo(commitHash);
        assertThat(result.getBranchName()).isEqualTo(branchName);
        assertThat(result.getIndexedAt()).isNotNull();

        verify(revisionPersistencePort).save(any(GitRepositoryRevision.class));
    }

    @Test
    void shouldCheckRepositoryBeforeCheckingForDuplicateRevision() {
        UUID repositoryId = UUID.randomUUID();
        CommitHash commitHash = new CommitHash(
                "d1b2c3d4e5f6789012345678901234567890abcd"
        );

        when(repositoryPersistencePort.existsById(repositoryId))
                .thenReturn(false);

        assertThatThrownBy(() ->
                useCase.register(repositoryId, commitHash, "main")
        )
                .isInstanceOf(GitRepositoryNotFoundException.class);

        verify(repositoryPersistencePort).existsById(repositoryId);

        verify(revisionPersistencePort, never())
                .findByRepositoryIdAndCommitHash(any(), anyString());

        verify(revisionPersistencePort, never()).save(any());
    }
}
