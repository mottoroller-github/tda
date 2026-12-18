package de.tda.review.infrastructure.persistence.mapper;

import de.tda.review.domain.model.ReviewSession;
import de.tda.review.infrastructure.persistence.entity.ReviewSessionEntity;
import org.springframework.stereotype.Component;

@Component
public class ReviewSessionMapper {

    public ReviewSessionEntity toEntity(ReviewSession session) {
        return new ReviewSessionEntity(
                session.id(),
                session.repositoryId(),
                session.revisionId(),
                session.status(),
                session.scope(),
                session.analysisVersion(),
                session.modelProvider(),
                session.modelName(),
                session.promptVersion(),
                session.createdAt(),
                session.startedAt(),
                session.completedAt(),
                session.updatedAt(),
                session.errorCode(),
                session.errorMessage()
        );
    }

    public ReviewSession toDomain(ReviewSessionEntity entity) {
        return new ReviewSession(
                entity.getId(),
                entity.getRepositoryId(),
                entity.getRevisionId(),
                entity.getStatus(),
                entity.getScope(),
                entity.getAnalysisVersion(),
                entity.getModelProvider(),
                entity.getModelName(),
                entity.getPromptVersion(),
                entity.getCreatedAt(),
                entity.getStartedAt(),
                entity.getCompletedAt(),
                entity.getUpdatedAt(),
                entity.getErrorCode(),
                entity.getErrorMessage()
        );
    }
}
