package de.tda.review.api.dto;

import de.tda.review.domain.model.ReviewFinding;

import java.time.Instant;
import java.util.UUID;

public record ReviewFindingResponse(
        UUID id,
        UUID reviewSessionId,
        UUID revisionId,
        UUID fileId,
        String category,
        String severity,
        String title,
        String description,
        String recommendation,
        String ruleId,
        String analyzer,
        String fingerprint,
        int startLine,
        Integer endLine,
        Double confidence,
        Instant createdAt
) {

    public static ReviewFindingResponse from(ReviewFinding finding) {
        return new ReviewFindingResponse(
                finding.id(),
                finding.reviewSessionId(),
                finding.revisionId(),
                finding.fileId(),
                finding.category(),
                finding.severity().name(),
                finding.title(),
                finding.description(),
                finding.recommendation(),
                finding.ruleId(),
                finding.analyzer().name(),
                finding.fingerprint(),
                finding.startLine(),
                finding.endLine(),
                finding.confidence(),
                finding.createdAt()
        );
    }
}
