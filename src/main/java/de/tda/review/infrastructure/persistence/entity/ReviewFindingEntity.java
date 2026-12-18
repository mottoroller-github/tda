package de.tda.review.infrastructure.persistence.entity;

import de.tda.review.domain.model.ReviewFinding.Analyzer;
import de.tda.review.domain.model.ReviewFinding.Severity;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "review_finding")
public class ReviewFindingEntity {

    @Id
    private UUID id;

    @Column(name = "review_session_id", nullable = false)
    private UUID reviewSessionId;

    @Column(name = "revision_id", nullable = false)
    private UUID revisionId;

    @Column(name = "file_id", nullable = false)
    private UUID fileId;

    @Column(nullable = false)
    private String category;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Severity severity;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(columnDefinition = "TEXT")
    private String recommendation;

    @Column(name = "rule_id")
    private String ruleId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Analyzer analyzer;

    @Column(nullable = false, length = 64)
    private String fingerprint;

    @Column(name = "start_line", nullable = false)
    private int startLine;

    @Column(name = "end_line")
    private Integer endLine;

    private Double confidence;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected ReviewFindingEntity() {
    }

    public ReviewFindingEntity(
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
        this.id = id;
        this.reviewSessionId = reviewSessionId;
        this.revisionId = revisionId;
        this.fileId = fileId;
        this.category = category;
        this.severity = severity;
        this.title = title;
        this.description = description;
        this.recommendation = recommendation;
        this.ruleId = ruleId;
        this.analyzer = analyzer;
        this.fingerprint = fingerprint;
        this.startLine = startLine;
        this.endLine = endLine;
        this.confidence = confidence;
        this.createdAt = createdAt;
    }

    public UUID getId() { return id; }
    public UUID getReviewSessionId() { return reviewSessionId; }
    public UUID getRevisionId() { return revisionId; }
    public UUID getFileId() { return fileId; }
    public String getCategory() { return category; }
    public Severity getSeverity() { return severity; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getRecommendation() { return recommendation; }
    public String getRuleId() { return ruleId; }
    public Analyzer getAnalyzer() { return analyzer; }
    public String getFingerprint() { return fingerprint; }
    public int getStartLine() { return startLine; }
    public Integer getEndLine() { return endLine; }
    public Double getConfidence() { return confidence; }
    public Instant getCreatedAt() { return createdAt; }
}
