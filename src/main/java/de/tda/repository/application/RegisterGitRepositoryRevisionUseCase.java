package de.tda.repository.application;

import de.tda.repository.application.port.GitRepositoryPersistencePort;
import de.tda.repository.application.port.GitRepositoryRevisionPersistencePort;
import de.tda.repository.domain.exception.GitRepositoryNotFoundException;
import de.tda.repository.domain.exception.GitRepositoryRevisionAlreadyExistsException;
import de.tda.repository.domain.model.GitRepositoryRevision;
import de.tda.repository.domain.valueobject.CommitHash;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Service
public class RegisterGitRepositoryRevisionUseCase {

    private final GitRepositoryPersistencePort repositoryPersistencePort;
    private final GitRepositoryRevisionPersistencePort revisionPersistencePort;

    public RegisterGitRepositoryRevisionUseCase(
            GitRepositoryPersistencePort repositoryPersistencePort,
            GitRepositoryRevisionPersistencePort revisionPersistencePort
    ) {
        this.repositoryPersistencePort = repositoryPersistencePort;
        this.revisionPersistencePort = revisionPersistencePort;
    }

    @Transactional
    public GitRepositoryRevision register(
            UUID repositoryId,
            CommitHash commitHash,
            String branchName
    ) {
        if (!repositoryPersistencePort.existsById(repositoryId)) {
            throw new GitRepositoryNotFoundException(repositoryId);
        }

        if (revisionPersistencePort.findByRepositoryIdAndCommitHash(
                repositoryId,
                commitHash.value()
        ).isPresent()) {
            throw new GitRepositoryRevisionAlreadyExistsException(
                    repositoryId,
                    commitHash.value()
            );
        }

        GitRepositoryRevision revision = new GitRepositoryRevision(
                UUID.randomUUID(),
                repositoryId,
                commitHash,
                branchName,
                Instant.now()
        );

        return revisionPersistencePort.save(revision);
    }

    @Transactional(readOnly = true)
    public Optional<GitRepositoryRevision> findByRepositoryIdAndCommitHash(
            UUID repositoryId,
            CommitHash commitHash
    ) {
        return revisionPersistencePort.findByRepositoryIdAndCommitHash(
                repositoryId,
                commitHash.value()
        );
    }
}
