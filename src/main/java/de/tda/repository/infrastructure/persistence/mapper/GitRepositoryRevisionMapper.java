package de.tda.repository.infrastructure.persistence.mapper;

import de.tda.repository.domain.model.GitRepositoryRevision;
import de.tda.repository.domain.valueobject.CommitHash;
import de.tda.repository.infrastructure.persistence.entity.GitRepositoryRevisionEntity;

public final class GitRepositoryRevisionMapper {

    private GitRepositoryRevisionMapper() {
    }

    public static GitRepositoryRevisionEntity toEntity(
            GitRepositoryRevision revision
    ) {
        return new GitRepositoryRevisionEntity(
                revision.getId(),
                revision.getRepositoryId(),
                revision.getCommitHash().value(),
                revision.getBranchName(),
                revision.getIndexedAt()
        );
    }

    public static GitRepositoryRevision toDomain(
            GitRepositoryRevisionEntity entity
    ) {
        return new GitRepositoryRevision(
                entity.getId(),
                entity.getRepositoryId(),
                new CommitHash(entity.getCommitHash()),
                entity.getBranchName(),
                entity.getIndexedAt()
        );
    }
}
