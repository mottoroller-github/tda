package de.tda.repository.domain.model;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class GitRepositoryFileTest {

    private static final UUID FILE_ID = UUID.randomUUID();
    private static final UUID REPOSITORY_ID = UUID.randomUUID();
    private static final UUID REVISION_ID = UUID.randomUUID();
    private static final String VALID_HASH = "a".repeat(64);

    @Test
    void shouldCreateRepositoryFileWithValidValues() {
        GitRepositoryFile file = new GitRepositoryFile(
                FILE_ID,
                REPOSITORY_ID,
                REVISION_ID,
                "src/main/java/App.java",
                VALID_HASH,
                "Java",
                1024
        );

        assertThat(file.getId()).isEqualTo(FILE_ID);
        assertThat(file.getRevisionId()).isEqualTo(REVISION_ID);
        assertThat(file.getPath()).isEqualTo("src/main/java/App.java");
        assertThat(file.getContentHash()).isEqualTo(VALID_HASH);
        assertThat(file.getLanguage()).isEqualTo("Java");
        assertThat(file.getSizeBytes()).isEqualTo(1024);
    }

    @Test
    void shouldAllowNullLanguage() {
        GitRepositoryFile file = new GitRepositoryFile(
                FILE_ID,
                REPOSITORY_ID,
                REVISION_ID,
                "README.md",
                VALID_HASH,
                null,
                100
        );

        assertThat(file.getLanguage()).isNull();
    }

    @Test
    void shouldRejectNegativeFileSize() {
        assertThatThrownBy(() -> new GitRepositoryFile(
                FILE_ID,
                REPOSITORY_ID,
                REVISION_ID,
                "README.md",
                VALID_HASH,
                "Markdown",
                -1
        ))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("must not be negative");
    }

    @Test
    void shouldRejectBlankPath() {
        assertThatThrownBy(() -> new GitRepositoryFile(
                FILE_ID,
                REPOSITORY_ID,
                REVISION_ID,
                " ",
                VALID_HASH,
                "Java",
                100
        ))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("relative Git path");
    }

    @Test
    void shouldRejectAbsoluteUnixPath() {
        assertThatThrownBy(() -> new GitRepositoryFile(
                FILE_ID,
                REPOSITORY_ID,
                REVISION_ID,
                "/etc/passwd",
                VALID_HASH,
                null,
                100
        ))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("relative Git path");
    }

    @Test
    void shouldRejectWindowsDrivePath() {
        assertThatThrownBy(() -> new GitRepositoryFile(
                FILE_ID,
                REPOSITORY_ID,
                REVISION_ID,
                "C:/Windows/file.txt",
                VALID_HASH,
                null,
                100
        ))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("relative Git path");
    }

    @Test
    void shouldRejectPathTraversal() {
        assertThatThrownBy(() -> new GitRepositoryFile(
                FILE_ID,
                REPOSITORY_ID,
                REVISION_ID,
                "src/../../secret.txt",
                VALID_HASH,
                null,
                100
        ))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("relative Git path");
    }

    @Test
    void shouldRejectBackslashesInPath() {
        assertThatThrownBy(() -> new GitRepositoryFile(
                FILE_ID,
                REPOSITORY_ID,
                REVISION_ID,
                "src\\main\\App.java",
                VALID_HASH,
                "Java",
                100
        ))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("relative Git path");
    }

    @Test
    void shouldRejectHashWithInvalidLength() {
        assertThatThrownBy(() -> new GitRepositoryFile(
                FILE_ID,
                REPOSITORY_ID,
                REVISION_ID,
                "README.md",
                "a".repeat(63),
                null,
                100
        ))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("valid SHA-256");
    }

    @Test
    void shouldRejectHashWithInvalidCharacters() {
        assertThatThrownBy(() -> new GitRepositoryFile(
                FILE_ID,
                REPOSITORY_ID,
                REVISION_ID,
                "README.md",
                "g".repeat(64),
                null,
                100
        ))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("valid SHA-256");
    }

    @Test
    void shouldRejectNullPath() {
        assertThatThrownBy(() -> new GitRepositoryFile(
                FILE_ID,
                REPOSITORY_ID,
                REVISION_ID,
                null,
                VALID_HASH,
                null,
                100
        ))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("File path must not be null");
    }

    @Test
    void shouldRejectNullHash() {
        assertThatThrownBy(() -> new GitRepositoryFile(
                FILE_ID,
                REPOSITORY_ID,
                REVISION_ID,
                "README.md",
                null,
                null,
                100
        ))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("Content hash must not be null");
    }

    @Test
    void shouldRejectDotPathSegment() {
        assertThatThrownBy(() -> new GitRepositoryFile(
                FILE_ID,
                REPOSITORY_ID,
                REVISION_ID,
                "src/./App.java",
                VALID_HASH,
                "Java",
                100
        ))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("relative Git path");
    }

    @Test
    void shouldRejectTrailingSlash() {
        assertThatThrownBy(() -> new GitRepositoryFile(
                FILE_ID,
                REPOSITORY_ID,
                REVISION_ID,
                "src/main/",
                VALID_HASH,
                null,
                100
        ))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("relative Git path");
    }

    @Test
    void shouldRejectDoubleSlash() {
        assertThatThrownBy(() -> new GitRepositoryFile(
                FILE_ID,
                REPOSITORY_ID,
                REVISION_ID,
                "src//main/App.java",
                VALID_HASH,
                "Java",
                100
        ))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("relative Git path");
    }
}
