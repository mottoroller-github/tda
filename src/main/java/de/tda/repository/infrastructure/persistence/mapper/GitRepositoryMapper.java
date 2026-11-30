package de.tda.repository.infrastructure.persistence.mapper;

import de.tda.repository.domain.model.GitRepository;
import de.tda.repository.infrastructure.persistence.entity.GitRepositoryEntity;

public final class GitRepositoryMapper {

    private GitRepositoryMapper() {
    }

    public static GitRepositoryEntity toEntity(GitRepository repository) {
        return new GitRepositoryEntity(
                repository.getId(),
                repository.getCloneUrl(),
                repository.getDisplayName(),
                repository.getDefaultBranch(),
                repository.getCreatedAt(),
                repository.getUpdatedAt()
        );
    }

    public static GitRepository toDomain(GitRepositoryEntity entity) {
        return new GitRepository(
                entity.getId(),
                entity.getCloneUrl(),
                entity.getDisplayName(),
                entity.getDefaultBranch(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }
}
