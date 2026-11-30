package de.tda.repository.domain.valueobject;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CommitHashTest {

    @Test
    void shouldAcceptValidSha1Hash() {
        String hash = "a".repeat(40);

        CommitHash commitHash = new CommitHash(hash);

        assertThat(commitHash.value()).isEqualTo(hash);
    }

    @Test
    void shouldAcceptValidSha256Hash() {
        String hash = "a".repeat(64);

        CommitHash commitHash = new CommitHash(hash);

        assertThat(commitHash.value()).isEqualTo(hash);
    }

    @Test
    void shouldConvertHashToLowercase() {
        String hash = "A".repeat(40);

        CommitHash commitHash = new CommitHash(hash);

        assertThat(commitHash.value()).isEqualTo("a".repeat(40));
    }

    @Test
    void shouldRejectInvalidHashLength() {
        String hash = "a".repeat(39);

        assertThatThrownBy(() -> new CommitHash(hash))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("valid SHA-1 or SHA-256");
    }

    @Test
    void shouldRejectHashContainingInvalidCharacters() {
        String hash = "g".repeat(40);

        assertThatThrownBy(() -> new CommitHash(hash))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("valid SHA-1 or SHA-256");
    }

    @Test
    void shouldRejectNullHash() {
        assertThatThrownBy(() -> new CommitHash(null))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("must not be null");
    }
}
