package de.tda.repository.infrastructure.git;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JGitOperationsAdapterTest {

    private JGitOperationsAdapter adapter;

    @TempDir
    Path tempDirectory;

    @BeforeEach
    void setUp() {
        adapter = new JGitOperationsAdapter();
    }

    @Test
    void shouldRejectNonHttpsCloneUrl() {

        Path targetDirectory = tempDirectory.resolve("repository");

        assertThatThrownBy(() ->
                adapter.cloneRepository(
                        "http://example.com/repository.git",
                        targetDirectory
                )
        )
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Only HTTPS clone URLs are allowed");

        assertThat(Files.exists(targetDirectory)).isFalse();
    }

    @Test
    void shouldRejectExistingTargetDirectory() throws Exception {

        Path targetDirectory = tempDirectory.resolve("repository");

        Files.createDirectory(targetDirectory);

        assertThatThrownBy(() ->
                adapter.cloneRepository(
                        "https://example.com/repository.git",
                        targetDirectory
                )
        )
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Target directory must not already exist");
    }

    @Test
    void shouldRejectNullTargetDirectory() {

        assertThatThrownBy(() ->
                adapter.cloneRepository(
                        "https://example.com/repository.git",
                        null
                )
        )
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Target directory must not be null");
    }

    @Test
    void shouldRejectBlankCloneUrl() {

        Path targetDirectory = tempDirectory.resolve("repository");

        assertThatThrownBy(() ->
                adapter.cloneRepository(
                        " ",
                        targetDirectory
                )
        )
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Clone URL must not be blank");
    }
}
