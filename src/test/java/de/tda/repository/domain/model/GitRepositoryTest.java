package de.tda.repository.domain.model;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class GitRepositoryTest {

    private static final UUID REPOSITORY_ID = UUID.randomUUID();
    private static final Instant CREATED_AT = Instant.parse("2026-01-01T10:00:00Z");
    private static final Instant UPDATED_AT = Instant.parse("2026-01-02T10:00:00Z");

    @Test
    void shouldCreateRepositoryWithValidValues() {
        GitRepository repository = new GitRepository(
                REPOSITORY_ID,
                "https://github.com/example/project.git",
                "Example Project",
                "main",
                CREATED_AT,
                UPDATED_AT
        );

        assertThat(repository.getId()).isEqualTo(REPOSITORY_ID);
        assertThat(repository.getCloneUrl())
                .isEqualTo("https://github.com/example/project.git");
        assertThat(repository.getDisplayName()).isEqualTo("Example Project");
        assertThat(repository.getDefaultBranch()).isEqualTo("main");
        assertThat(repository.getCreatedAt()).isEqualTo(CREATED_AT);
        assertThat(repository.getUpdatedAt()).isEqualTo(UPDATED_AT);
    }

    @Test
    void shouldRejectNullId() {
        assertThatThrownBy(() -> new GitRepository(
                null,
                "https://github.com/example/project.git",
                "Example Project",
                "main",
                CREATED_AT,
                UPDATED_AT
        ))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void shouldRejectNullCloneUrl() {
        assertThatThrownBy(() -> new GitRepository(
                REPOSITORY_ID,
                null,
                "Example Project",
                "main",
                CREATED_AT,
                UPDATED_AT
        ))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void shouldRejectNullDisplayName() {
        assertThatThrownBy(() -> new GitRepository(
                REPOSITORY_ID,
                "https://github.com/example/project.git",
                null,
                "main",
                CREATED_AT,
                UPDATED_AT
        ))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void shouldRejectNullDefaultBranch() {
        assertThatThrownBy(() -> new GitRepository(
                REPOSITORY_ID,
                "https://github.com/example/project.git",
                "Example Project",
                null,
                CREATED_AT,
                UPDATED_AT
        ))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void shouldRejectNullCreatedAt() {
        assertThatThrownBy(() -> new GitRepository(
                REPOSITORY_ID,
                "https://github.com/example/project.git",
                "Example Project",
                "main",
                null,
                UPDATED_AT
        ))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void shouldRejectNullUpdatedAt() {
        assertThatThrownBy(() -> new GitRepository(
                REPOSITORY_ID,
                "https://github.com/example/project.git",
                "Example Project",
                "main",
                CREATED_AT,
                null
        ))
                .isInstanceOf(NullPointerException.class);
    }
}
