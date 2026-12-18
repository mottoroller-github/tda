package de.tda.review.domain.model;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public record ReviewFinding(
        UUID id,
        UUID reviewSessionId,
        UUID revisionId,
        UUID fileId,
        String category,
        Severity severity,
        String title,
        String description,
        String recommendation,
        String ruleId,
        Analyzer analyzer,
        String fingerprint,
        int startLine,
        Integer endLine,
        Double confidence,
        Instant createdAt
) {

    public ReviewFinding {
        Objects.requireNonNull(id, "Finding ID must not be null");
        Objects.requireNonNull(reviewSessionId, "Review session ID must not be null");
        Objects.requireNonNull(revisionId, "Revision ID must not be null");
        Objects.requireNonNull(fileId, "File ID must not be null");

        if (category == null || category.isBlank()) {
            throw new IllegalArgumentException("Category must not be blank");
        }

        Objects.requireNonNull(severity, "Severity must not be null");

        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Title must not be blank");
        }

        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("Description must not be blank");
        }

        if (fingerprint == null || !fingerprint.matches("[0-9a-f]{64}")) {
            throw new IllegalArgumentException("Fingerprint must be a SHA-256 hash");
        }

        Objects.requireNonNull(analyzer, "Analyzer must not be null");

        if (startLine < 1) {
            throw new IllegalArgumentException("Start line must be at least 1");
        }

        if (endLine != null && endLine < startLine) {
            throw new IllegalArgumentException("End line must not be before start line");
        }

        if (confidence != null && (confidence < 0 || confidence > 1)) {
            throw new IllegalArgumentException("Confidence must be between 0 and 1");
        }

        Objects.requireNonNull(createdAt, "Created at must not be null");
    }

    public enum Severity {
        INFO,
        LOW,
        MEDIUM,
        HIGH,
        CRITICAL
    }

    public enum Analyzer {
        SONARQUBE,
        SPOTBUGS,
        DEPENDENCY_CHECK,
        TDA
    }
}
