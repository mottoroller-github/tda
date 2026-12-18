package de.tda.review.infrastructure.persistence.mapper;

import de.tda.review.domain.model.ReviewFinding;
import de.tda.review.infrastructure.persistence.entity.ReviewFindingEntity;
import org.springframework.stereotype.Component;

@Component
public class ReviewFindingMapper {

    public ReviewFindingEntity toEntity(ReviewFinding finding) {
        return new ReviewFindingEntity(
                finding.id(),
                finding.reviewSessionId(),
                finding.revisionId(),
                finding.fileId(),
                finding.category(),
                finding.severity(),
                finding.title(),
                finding.description(),
                finding.recommendation(),
                finding.ruleId(),
                finding.analyzer(),
                finding.fingerprint(),
                finding.startLine(),
                finding.endLine(),
                finding.confidence(),
                finding.createdAt()
        );
    }

    public ReviewFinding toDomain(ReviewFindingEntity entity) {
        return new ReviewFinding(
                entity.getId(),
                entity.getReviewSessionId(),
                entity.getRevisionId(),
                entity.getFileId(),
                entity.getCategory(),
                entity.getSeverity(),
                entity.getTitle(),
                entity.getDescription(),
                entity.getRecommendation(),
                entity.getRuleId(),
                entity.getAnalyzer(),
                entity.getFingerprint(),
                entity.getStartLine(),
                entity.getEndLine(),
                entity.getConfidence(),
                entity.getCreatedAt()
        );
    }
}
