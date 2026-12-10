package de.tda.repository.infrastructure.persistence;

import de.tda.repository.infrastructure.persistence.entity.GitRepositoryRevisionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface GitRepositoryRevisionJpaRepository
        extends JpaRepository<GitRepositoryRevisionEntity, UUID> {

    Optional<GitRepositoryRevisionEntity> findByRepositoryIdAndCommitHash(
            UUID repositoryId,
            String commitHash
    );

    List<GitRepositoryRevisionEntity> findAllByRepositoryId(UUID repositoryId);
}
