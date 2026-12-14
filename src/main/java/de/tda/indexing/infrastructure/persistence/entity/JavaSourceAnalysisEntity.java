package de.tda.indexing.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.UUID;

@Entity
@Table(name = "java_source_analysis")
public class JavaSourceAnalysisEntity {

    @Id
    private UUID id;

    @Column(name = "repository_id", nullable = false)
    private UUID repositoryId;

    @Column(name = "revision_id", nullable = false)
    private UUID revisionId;

    @Column(name = "file_id", nullable = false)
    private UUID fileId;

    @Column(name = "package_name")
    private String packageName;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "imports", columnDefinition = "jsonb", nullable = false)
    private String imports;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "classes", columnDefinition = "jsonb", nullable = false)
    private String classes;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "interfaces", columnDefinition = "jsonb", nullable = false)
    private String interfaces;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "enums", columnDefinition = "jsonb", nullable = false)
    private String enums;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "methods", columnDefinition = "jsonb", nullable = false)
    private String methods;

    protected JavaSourceAnalysisEntity() {
    }

    public JavaSourceAnalysisEntity(UUID id, UUID repositoryId, UUID revisionId, UUID fileId, String packageName,
                                    String imports, String classes, String interfaces, String enums, String methods) {
        this.id = id;
        this.repositoryId = repositoryId;
        this.revisionId = revisionId;
        this.fileId = fileId;
        this.packageName = packageName;
        this.imports = imports;
        this.classes = classes;
        this.interfaces = interfaces;
        this.enums = enums;
        this.methods = methods;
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

    public UUID getFileId() {
        return fileId;
    }

    public String getPackageName() {
        return packageName;
    }

    public String getImports() {
        return imports;
    }

    public String getClasses() {
        return classes;
    }

    public String getInterfaces() {
        return interfaces;
    }

    public String getEnums() {
        return enums;
    }

    public String getMethods() {
        return methods;
    }
}
