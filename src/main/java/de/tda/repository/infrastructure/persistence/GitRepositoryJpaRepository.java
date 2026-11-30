package de.tda.repository.infrastructure.persistence;

import de.tda.repository.infrastructure.persistence.entity.GitRepositoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface GitRepositoryJpaRepository
        extends JpaRepository<GitRepositoryEntity, UUID> {
}
