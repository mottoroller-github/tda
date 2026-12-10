package de.tda.repository.application.port;

import de.tda.repository.domain.model.GitRepositoryRevision;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface GitRepositoryRevisionPersistencePort {

    GitRepositoryRevision save(GitRepositoryRevision revision);

    Optional<GitRepositoryRevision> findById(UUID id);

    Optional<GitRepositoryRevision> findByRepositoryIdAndCommitHash(
            UUID repositoryId,
            String commitHash
    );

    List<GitRepositoryRevision> findAllByRepositoryId(UUID repositoryId);
}
