package de.tda.repository.infrastructure.persistence.mapper;

import de.tda.repository.domain.model.GitRepositoryRevision;
import de.tda.repository.domain.valueobject.CommitHash;
import de.tda.repository.infrastructure.persistence.entity.GitRepositoryRevisionEntity;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class GitRepositoryRevisionMapperTest {

    @Test
    void shouldMapDomainToEntity() {
        UUID id = UUID.randomUUID();
        UUID repositoryId = UUID.randomUUID();
        CommitHash commitHash = new CommitHash(
                "a1b2c3d4e5f6789012345678901234567890abcd"
        );
        String branchName = "main";
        Instant indexedAt = Instant.parse("2026-01-15T10:00:00Z");

        GitRepositoryRevision revision = new GitRepositoryRevision(
                id,
                repositoryId,
                commitHash,
                branchName,
                indexedAt
        );

        GitRepositoryRevisionEntity entity =
                GitRepositoryRevisionMapper.toEntity(revision);

        assertEquals(id, entity.getId());
        assertEquals(repositoryId, entity.getRepositoryId());
        assertEquals(commitHash.value(), entity.getCommitHash());
        assertEquals(branchName, entity.getBranchName());
        assertEquals(indexedAt, entity.getIndexedAt());
    }

    @Test
    void shouldMapEntityToDomain() {
        UUID id = UUID.randomUUID();
        UUID repositoryId = UUID.randomUUID();
        String commitHash = "a1b2c3d4e5f6789012345678901234567890abcd";
        String branchName = "main";
        Instant indexedAt = Instant.parse("2026-01-15T10:00:00Z");

        GitRepositoryRevisionEntity entity =
                new GitRepositoryRevisionEntity(
                        id,
                        repositoryId,
                        commitHash,
                        branchName,
                        indexedAt
                );

        GitRepositoryRevision revision =
                GitRepositoryRevisionMapper.toDomain(entity);

        assertEquals(id, revision.getId());
        assertEquals(repositoryId, revision.getRepositoryId());
        assertEquals(commitHash, revision.getCommitHash().value());
        assertEquals(branchName, revision.getBranchName());
        assertEquals(indexedAt, revision.getIndexedAt());
    }
}
