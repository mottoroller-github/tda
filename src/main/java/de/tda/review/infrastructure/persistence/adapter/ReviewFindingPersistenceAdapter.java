package de.tda.review.infrastructure.persistence.adapter;

import de.tda.review.application.port.ReviewFindingPersistencePort;
import de.tda.review.domain.model.ReviewFinding;
import de.tda.review.infrastructure.persistence.mapper.ReviewFindingMapper;
import de.tda.review.infrastructure.persistence.repository.ReviewFindingJpaRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
@Transactional
public class ReviewFindingPersistenceAdapter
        implements ReviewFindingPersistencePort {

    private final ReviewFindingJpaRepository repository;
    private final ReviewFindingMapper mapper;

    public ReviewFindingPersistenceAdapter(
            ReviewFindingJpaRepository repository,
            ReviewFindingMapper mapper
    ) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public ReviewFinding save(ReviewFinding finding) {
        return mapper.toDomain(
                repository.save(mapper.toEntity(finding))
        );
    }

    @Override
    public List<ReviewFinding> saveAll(List<ReviewFinding> findings) {
        var entities = findings.stream()
                .map(mapper::toEntity)
                .toList();

        return repository.saveAll(entities).stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ReviewFinding> findById(UUID id) {
        return repository.findById(id)
                .map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReviewFinding> findAllByReviewSessionId(UUID reviewSessionId) {
        return repository.findAllByReviewSessionId(reviewSessionId).stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReviewFinding> findAllByRevisionId(UUID revisionId) {
        return repository.findAllByRevisionId(revisionId).stream()
                .map(mapper::toDomain)
                .toList();
    }
}
