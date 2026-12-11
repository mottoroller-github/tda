package de.tda.repository.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "repository_file")
public class GitRepositoryFileEntity {

    @Id
    private UUID id;

    @Column(nullable = false)
    private UUID repositoryId;

    @Column(nullable = false)
    private UUID revisionId;

    @Column(nullable = false)
    private String path;

    @Column(nullable = false, length = 64)
    private String contentHash;

    @Column
    private String language;

    @Column(nullable = false)
    private long sizeBytes;

    protected GitRepositoryFileEntity() {
    }

    public GitRepositoryFileEntity(
            UUID id,
            UUID repositoryId,
            UUID revisionId,
            String path,
            String contentHash,
            String language,
            long sizeBytes) {
        this.id = id;
        this.repositoryId = repositoryId;
        this.revisionId = revisionId;
        this.path = path;
        this.contentHash = contentHash;
        this.language = language;
        this.sizeBytes = sizeBytes;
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
