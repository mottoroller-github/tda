package de.tda.indexing.infrastructure.filesystem;

import de.tda.indexing.application.port.SourceFileMetadataPort;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

@Component
public class SourceFileMetadataAdapter implements SourceFileMetadataPort {

    @Override
    public String calculateSha256(
            Path repositoryDirectory,
            Path relativeFilePath
    ) {
        Path file = resolveAndValidateFile(
                repositoryDirectory,
                relativeFilePath
        );

        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            try (InputStream inputStream = Files.newInputStream(
                    file,
                    LinkOption.NOFOLLOW_LINKS
            )) {
                byte[] buffer = new byte[8192];
                int bytesRead;

                while ((bytesRead = inputStream.read(buffer)) != -1) {
                    digest.update(buffer, 0, bytesRead);
                }
            }

            return HexFormat.of().formatHex(digest.digest());

        } catch (IOException | NoSuchAlgorithmException exception) {
            throw new IllegalStateException(
                    "Failed to calculate file content hash",
                    exception
            );
        }
    }

    @Override
    public long getFileSize(
            Path repositoryDirectory,
            Path relativeFilePath
    ) {
        Path file = resolveAndValidateFile(
                repositoryDirectory,
                relativeFilePath
        );

        try {
            return Files.size(file);
        } catch (IOException exception) {
            throw new IllegalStateException(
                    "Failed to determine file size",
                    exception
            );
        }
    }

    private Path resolveAndValidateFile(
            Path repositoryDirectory,
            Path relativeFilePath
    ) {
        if (repositoryDirectory == null || relativeFilePath == null) {
            throw new IllegalArgumentException(
                    "Repository directory and file path must not be null"
            );
        }

        Path root = repositoryDirectory.toAbsolutePath().normalize();

        if (relativeFilePath.isAbsolute()) {
            throw new IllegalArgumentException(
                    "File path must be relative"
            );
        }

        Path file = root.resolve(relativeFilePath).normalize();

        if (!file.startsWith(root) || file.equals(root)) {
            throw new IllegalArgumentException(
                    "File path must stay inside the repository directory"
            );
        }

        if (!Files.isDirectory(root, LinkOption.NOFOLLOW_LINKS)
                || !Files.isRegularFile(file, LinkOption.NOFOLLOW_LINKS)) {
            throw new IllegalArgumentException(
                    "Source file must be a regular file inside the repository"
            );
        }

        Path current = root;

        for (Path segment : root.relativize(file)) {
            current = current.resolve(segment);

            if (Files.isSymbolicLink(current)) {
                throw new IllegalArgumentException(
                        "Symbolic links are not allowed in source file paths"
                );
            }
        }

        return file;
    }
}
