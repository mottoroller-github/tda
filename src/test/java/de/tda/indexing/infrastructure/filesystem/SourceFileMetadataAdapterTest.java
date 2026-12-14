package de.tda.indexing.infrastructure.filesystem;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SourceFileMetadataAdapterTest {

    @TempDir
    Path temporaryDirectory;

    private SourceFileMetadataAdapter adapter;
    private Path repositoryDirectory;

    @BeforeEach
    void setUp() throws Exception {
        adapter = new SourceFileMetadataAdapter();
        repositoryDirectory = temporaryDirectory.resolve("repository");

        Files.createDirectory(repositoryDirectory);
    }

    @Test
    void shouldCalculateSha256() throws Exception {
        Path file = repositoryDirectory.resolve("Example.java");
        String content = "Hello TDA";
        Files.writeString(file, content);

        String expectedHash = HexFormat.of().formatHex(
                MessageDigest.getInstance("SHA-256")
                        .digest(content.getBytes(StandardCharsets.UTF_8))
        );

        String actualHash = adapter.calculateSha256(
                repositoryDirectory,
                Path.of("Example.java")
        );

        assertThat(actualHash).isEqualTo(expectedHash);
        assertThat(actualHash).hasSize(64);
    }

    @Test
    void shouldReturnFileSize() throws Exception {
        Path file = repositoryDirectory.resolve("Example.java");
        Files.writeString(file, "Hello TDA");

        long size = adapter.getFileSize(
                repositoryDirectory,
                Path.of("Example.java")
        );

        assertThat(size).isEqualTo(9);
    }

    @Test
    void shouldRejectPathOutsideRepository() {
        assertThatThrownBy(() ->
                adapter.calculateSha256(
                        repositoryDirectory,
                        Path.of("../outside.java")
                )
        ).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldRejectDirectoryInsteadOfFile() throws Exception {
        Files.createDirectory(repositoryDirectory.resolve("src"));

        assertThatThrownBy(() ->
                adapter.calculateSha256(
                        repositoryDirectory,
                        Path.of("src")
                )
        ).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldRejectNullRepositoryDirectory() {
        assertThatThrownBy(() ->
                adapter.calculateSha256(
                        null,
                        Path.of("Example.java")
                )
        ).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldRejectSymbolicLinks() throws Exception {
        Path outsideFile = temporaryDirectory.resolve("outside.java");
        Files.writeString(outsideFile, "class Outside {}");

        Path symbolicLink = repositoryDirectory.resolve("Linked.java");

        try {
            Files.createSymbolicLink(symbolicLink, outsideFile);
        } catch (UnsupportedOperationException
                 | java.io.IOException
                 | SecurityException exception) {
            return;
        }

        assertThatThrownBy(() ->
                adapter.calculateSha256(
                        repositoryDirectory,
                        Path.of("Linked.java")
                )
        ).isInstanceOf(IllegalArgumentException.class);
    }
}
