package de.tda.indexing.infrastructure.filesystem;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JavaSourceFileDiscoveryAdapterTest {

    @TempDir
    Path tempDirectory;

    private final JavaSourceFileDiscoveryAdapter adapter =
            new JavaSourceFileDiscoveryAdapter();

    @Test
    void shouldDiscoverJavaFilesAndReturnRelativePaths()
            throws IOException {

        Path sourceDirectory =
                tempDirectory.resolve("src/main/java/de/tda");

        Files.createDirectories(sourceDirectory);

        Files.writeString(
                sourceDirectory.resolve("Application.java"),
                "class Application {}"
        );

        Files.writeString(
                sourceDirectory.resolve("Service.java"),
                "class Service {}"
        );

        Files.writeString(
                tempDirectory.resolve("README.md"),
                "# Test repository"
        );

        Files.writeString(
                tempDirectory.resolve("pom.xml"),
                "<project/>"
        );

        Path gitDirectory = tempDirectory.resolve(".git");

        Files.createDirectories(gitDirectory);

        Files.writeString(
                gitDirectory.resolve("Internal.java"),
                "class Internal {}"
        );

        List<Path> result =
                adapter.discoverJavaFiles(tempDirectory);

        assertThat(result)
                .containsExactly(
                        Path.of("src/main/java/de/tda/Application.java"),
                        Path.of("src/main/java/de/tda/Service.java")
                );
    }

    @Test
    void shouldIgnoreSymbolicLinks()
            throws IOException {

        Path realFile = tempDirectory.resolve("Real.java");

        Files.writeString(
                realFile,
                "class Real {}"
        );

        Path symbolicLink =
                tempDirectory.resolve("Linked.java");

        try {
            Files.createSymbolicLink(symbolicLink, realFile);
        } catch (UnsupportedOperationException
                 | IOException
                 | SecurityException e) {
            return;
        }

        List<Path> result =
                adapter.discoverJavaFiles(tempDirectory);

        assertThat(result)
                .containsExactly(Path.of("Real.java"));
    }

    @Test
    void shouldRejectInvalidRepositoryDirectory() {

        Path nonExistingDirectory =
                tempDirectory.resolve("does-not-exist");

        assertThatThrownBy(
                () -> adapter.discoverJavaFiles(
                        nonExistingDirectory
                )
        )
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("valid directory");
    }

    @Test
    void shouldRejectNullRepositoryDirectory() {

        assertThatThrownBy(
                () -> adapter.discoverJavaFiles(null)
        )
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("must not be null");
    }
}
