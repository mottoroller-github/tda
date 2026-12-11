package de.tda.repository.infrastructure.persistence.mapper;

import de.tda.repository.domain.model.GitRepositoryFile;
import de.tda.repository.infrastructure.persistence.entity.GitRepositoryFileEntity;

public final class GitRepositoryFileMapper {

    private GitRepositoryFileMapper() {
    }

    public static GitRepositoryFileEntity toEntity(
            GitRepositoryFile file) {

        return new GitRepositoryFileEntity(
                file.getId(),
                file.getRepositoryId(),
                file.getRevisionId(),
                file.getPath(),
                file.getContentHash(),
                file.getLanguage(),
                file.getSizeBytes()
        );
    }

    public static GitRepositoryFile toDomain(
            GitRepositoryFileEntity entity) {

        return new GitRepositoryFile(
                entity.getId(),
                entity.getRepositoryId(),
                entity.getRevisionId(),
                entity.getPath(),
                entity.getContentHash(),
                entity.getLanguage(),
                entity.getSizeBytes()
        );
    }
}
