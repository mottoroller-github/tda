package de.tda.review.infrastructure.persistence.adapter;

import de.tda.review.application.port.ReviewSessionPersistencePort;
import de.tda.review.domain.model.ReviewSession;
import de.tda.review.infrastructure.persistence.mapper.ReviewSessionMapper;
import de.tda.review.infrastructure.persistence.repository.ReviewSessionJpaRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Component
@Transactional
public class ReviewSessionPersistenceAdapter
        implements ReviewSessionPersistencePort {

    private final ReviewSessionJpaRepository repository;
    private final ReviewSessionMapper mapper;

    public ReviewSessionPersistenceAdapter(
            ReviewSessionJpaRepository repository,
            ReviewSessionMapper mapper
    ) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public ReviewSession save(ReviewSession reviewSession) {
        var entity = mapper.toEntity(reviewSession);
        var savedEntity = repository.save(entity);
        return mapper.toDomain(savedEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ReviewSession> findById(UUID id) {
        return repository.findById(id)
                .map(mapper::toDomain);
    }
}
