package de.tda.repository.domain.model;

import de.tda.repository.domain.valueobject.CommitHash;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class GitRepositoryRevisionTest {

    private static final UUID REVISION_ID = UUID.randomUUID();
    private static final UUID REPOSITORY_ID = UUID.randomUUID();
    private static final CommitHash COMMIT_HASH =
            new CommitHash("a".repeat(40));
    private static final Instant INDEXED_AT =
            Instant.parse("2026-01-01T10:00:00Z");

    @Test
    void shouldCreateRepositoryRevisionWithValidValues() {
        GitRepositoryRevision revision = new GitRepositoryRevision(
                REVISION_ID,
                REPOSITORY_ID,
                COMMIT_HASH,
                "main",
                INDEXED_AT
        );

        assertThat(revision.getId()).isEqualTo(REVISION_ID);
        assertThat(revision.getRepositoryId()).isEqualTo(REPOSITORY_ID);
        assertThat(revision.getCommitHash()).isEqualTo(COMMIT_HASH);
        assertThat(revision.getBranchName()).isEqualTo("main");
        assertThat(revision.getIndexedAt()).isEqualTo(INDEXED_AT);
    }

    @Test
    void shouldRejectNullId() {
        assertThatThrownBy(() -> new GitRepositoryRevision(
                null,
                REPOSITORY_ID,
                COMMIT_HASH,
                "main",
                INDEXED_AT
        ))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void shouldRejectNullRepositoryId() {
        assertThatThrownBy(() -> new GitRepositoryRevision(
                REVISION_ID,
                null,
                COMMIT_HASH,
                "main",
                INDEXED_AT
        ))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void shouldRejectNullCommitHash() {
        assertThatThrownBy(() -> new GitRepositoryRevision(
                REVISION_ID,
                REPOSITORY_ID,
                null,
                "main",
                INDEXED_AT
        ))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void shouldRejectNullBranchName() {
        assertThatThrownBy(() -> new GitRepositoryRevision(
                REVISION_ID,
                REPOSITORY_ID,
                COMMIT_HASH,
                null,
                INDEXED_AT
        ))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void shouldRejectBlankBranchName() {
        assertThatThrownBy(() -> new GitRepositoryRevision(
                REVISION_ID,
                REPOSITORY_ID,
                COMMIT_HASH,
                "",
                INDEXED_AT
        ))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Branch name must not be blank");
    }

    @Test
    void shouldRejectBranchNameContainingOnlyWhitespace() {
        assertThatThrownBy(() -> new GitRepositoryRevision(
                REVISION_ID,
                REPOSITORY_ID,
                COMMIT_HASH,
                "   ",
                INDEXED_AT
        ))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Branch name must not be blank");
    }

    @Test
    void shouldRejectNullIndexedAt() {
        assertThatThrownBy(() -> new GitRepositoryRevision(
                REVISION_ID,
                REPOSITORY_ID,
                COMMIT_HASH,
                "main",
                null
        ))
                .isInstanceOf(NullPointerException.class);
    }
}
