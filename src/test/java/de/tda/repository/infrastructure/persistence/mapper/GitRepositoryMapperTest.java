package de.tda.repository.infrastructure.persistence.mapper;

import de.tda.repository.domain.model.GitRepository;
import de.tda.repository.infrastructure.persistence.entity.GitRepositoryEntity;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class GitRepositoryMapperTest {

    private static final UUID REPOSITORY_ID =
            UUID.fromString("11111111-1111-1111-1111-111111111111");

    private static final Instant CREATED_AT =
            Instant.parse("2026-01-01T10:00:00Z");

    private static final Instant UPDATED_AT =
            Instant.parse("2026-01-02T10:00:00Z");

    private static final String CLONE_URL =
            "https://github.com/example/project.git";

    private static final String DISPLAY_NAME = "Example Project";
    private static final String DEFAULT_BRANCH = "main";

    @Test
    void shouldMapDomainToEntity() {
        GitRepository repository = new GitRepository(
                REPOSITORY_ID,
                CLONE_URL,
                DISPLAY_NAME,
                DEFAULT_BRANCH,
                CREATED_AT,
                UPDATED_AT
        );

        GitRepositoryEntity entity = GitRepositoryMapper.toEntity(repository);

        assertThat(entity.getId()).isEqualTo(REPOSITORY_ID);
        assertThat(entity.getCloneUrl()).isEqualTo(CLONE_URL);
        assertThat(entity.getDisplayName()).isEqualTo(DISPLAY_NAME);
        assertThat(entity.getDefaultBranch()).isEqualTo(DEFAULT_BRANCH);
        assertThat(entity.getCreatedAt()).isEqualTo(CREATED_AT);
        assertThat(entity.getUpdatedAt()).isEqualTo(UPDATED_AT);
    }

    @Test
    void shouldMapEntityToDomain() {
        GitRepositoryEntity entity = new GitRepositoryEntity(
                REPOSITORY_ID,
                CLONE_URL,
                DISPLAY_NAME,
                DEFAULT_BRANCH,
                CREATED_AT,
                UPDATED_AT
        );

        GitRepository repository = GitRepositoryMapper.toDomain(entity);

        assertThat(repository.getId()).isEqualTo(REPOSITORY_ID);
        assertThat(repository.getCloneUrl()).isEqualTo(CLONE_URL);
        assertThat(repository.getDisplayName()).isEqualTo(DISPLAY_NAME);
        assertThat(repository.getDefaultBranch()).isEqualTo(DEFAULT_BRANCH);
        assertThat(repository.getCreatedAt()).isEqualTo(CREATED_AT);
        assertThat(repository.getUpdatedAt()).isEqualTo(UPDATED_AT);
    }

    @Test
    void shouldPreserveValuesInRoundTripMapping() {
        GitRepository original = new GitRepository(
                REPOSITORY_ID,
                CLONE_URL,
                DISPLAY_NAME,
                DEFAULT_BRANCH,
                CREATED_AT,
                UPDATED_AT
        );

        GitRepositoryEntity entity = GitRepositoryMapper.toEntity(original);
        GitRepository mappedBack = GitRepositoryMapper.toDomain(entity);

        assertThat(mappedBack.getId()).isEqualTo(original.getId());
        assertThat(mappedBack.getCloneUrl()).isEqualTo(original.getCloneUrl());
        assertThat(mappedBack.getDisplayName())
                .isEqualTo(original.getDisplayName());
        assertThat(mappedBack.getDefaultBranch())
                .isEqualTo(original.getDefaultBranch());
        assertThat(mappedBack.getCreatedAt())
                .isEqualTo(original.getCreatedAt());
        assertThat(mappedBack.getUpdatedAt())
                .isEqualTo(original.getUpdatedAt());
    }
}
