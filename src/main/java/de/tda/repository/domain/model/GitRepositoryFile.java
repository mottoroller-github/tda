package de.tda.repository.domain.model;

import java.util.Objects;
import java.util.UUID;
import java.util.regex.Pattern;

public class GitRepositoryFile {

    private static final Pattern HASH_PATTERN =
            Pattern.compile("^[0-9a-f]{64}$");

    private final UUID id;
    private final UUID repositoryId;
    private final UUID revisionId;
    private final String path;
    private final String contentHash;
    private final String language;
    private final long sizeBytes;

    public GitRepositoryFile(
            UUID id,
            UUID repositoryId,
            UUID revisionId,
            String path,
            String contentHash,
            String language,
            long sizeBytes
    ) {
        this.id = Objects.requireNonNull(id, "File ID must not be null");
        this.repositoryId = Objects.requireNonNull(
                repositoryId,
                "Repository ID must not be null"
        );
        this.revisionId = Objects.requireNonNull(
                revisionId,
                "Revision ID must not be null"
        );

        this.path = validatePath(path);
        this.contentHash = validateContentHash(contentHash);
        this.language = language;

        if (sizeBytes < 0) {
            throw new IllegalArgumentException("File size must not be negative");
        }

        this.sizeBytes = sizeBytes;
    }

    private static String validatePath(String path) {
        Objects.requireNonNull(path, "File path must not be null");

        if (path.isBlank()
                || path.startsWith("/")
                || path.matches("^[A-Za-z]:.*")
                || path.contains("\\")
                || path.contains("//")) {
            throw new IllegalArgumentException(
                    "File path must be a valid relative Git path"
            );
        }

        String[] segments = path.split("/", -1);

        for (String segment : segments) {
            if (segment.isBlank()
                    || segment.equals(".")
                    || segment.equals("..")) {
                throw new IllegalArgumentException(
                        "File path must be a valid relative Git path"
                );
            }
        }

        return path;
    }

    private static String validateContentHash(String contentHash) {
        Objects.requireNonNull(
                contentHash,
                "Content hash must not be null"
        );

        if (!HASH_PATTERN.matcher(contentHash).matches()) {
            throw new IllegalArgumentException(
                    "Content hash must be a valid SHA-256 hash"
            );
        }

        return contentHash;
    }

    public UUID getId() {
        return id;
    }

    public UUID getRepositoryId() {
        return repositoryId;
    }

    public UUID getRevisionId() {
        return revisionId;
    }

    public String getPath() {
        return path;
    }

    public String getContentHash() {
        return contentHash;
    }

    public String getLanguage() {
        return language;
    }

    public long getSizeBytes() {
        return sizeBytes;
    }
}
