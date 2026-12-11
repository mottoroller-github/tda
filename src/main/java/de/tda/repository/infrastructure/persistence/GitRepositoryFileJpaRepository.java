package de.tda.repository.infrastructure.persistence;

import de.tda.repository.infrastructure.persistence.entity.GitRepositoryFileEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface GitRepositoryFileJpaRepository
        extends JpaRepository<GitRepositoryFileEntity, UUID> {

    List<GitRepositoryFileEntity> findAllByRevisionId(UUID revisionId);
}
