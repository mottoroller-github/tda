package de.tda.review.infrastructure.persistence.adapter;

import de.tda.review.application.port.LlmExecutionPersistencePort;
import de.tda.review.domain.model.LlmExecution;
import de.tda.review.infrastructure.persistence.entity.LlmExecutionEntity;
import de.tda.review.infrastructure.persistence.mapper.LlmExecutionMapper;
import de.tda.review.infrastructure.persistence.repository.LlmExecutionJpaRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
@Transactional
public class LlmExecutionPersistenceAdapter
        implements LlmExecutionPersistencePort {

    private final LlmExecutionJpaRepository repository;
    private final LlmExecutionMapper mapper;

    public LlmExecutionPersistenceAdapter(
            LlmExecutionJpaRepository repository,
            LlmExecutionMapper mapper
    ) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public LlmExecution save(LlmExecution execution) {
        LlmExecutionEntity entity = mapper.toEntity(execution);
        LlmExecutionEntity savedEntity = repository.save(entity);
        return mapper.toDomain(savedEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<LlmExecution> findById(UUID id) {
        return repository.findById(id)
                .map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public List<LlmExecution> findAllByReviewSessionId(UUID reviewSessionId) {
        return repository.findAllByReviewSessionId(reviewSessionId)
                .stream()
                .map(mapper::toDomain)
                .toList();
    }
}
