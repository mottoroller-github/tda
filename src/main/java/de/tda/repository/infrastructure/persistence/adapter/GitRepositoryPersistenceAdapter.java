package de.tda.repository.infrastructure.persistence.adapter;

import de.tda.repository.application.port.GitRepositoryPersistencePort;
import de.tda.repository.domain.model.GitRepository;
import de.tda.repository.infrastructure.persistence.entity.GitRepositoryEntity;
import de.tda.repository.infrastructure.persistence.mapper.GitRepositoryMapper;
import de.tda.repository.infrastructure.persistence.GitRepositoryJpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@Transactional
public class GitRepositoryPersistenceAdapter
        implements GitRepositoryPersistencePort {

    private final GitRepositoryJpaRepository repositoryJpaRepository;

    public GitRepositoryPersistenceAdapter(
            GitRepositoryJpaRepository repositoryJpaRepository
    ) {
        this.repositoryJpaRepository = repositoryJpaRepository;
    }

    @Override
    public GitRepository save(GitRepository repository) {
        GitRepositoryEntity entity = GitRepositoryMapper.toEntity(repository);
        GitRepositoryEntity savedEntity = repositoryJpaRepository.save(entity);
        return GitRepositoryMapper.toDomain(savedEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<GitRepository> findById(UUID id) {
        return repositoryJpaRepository.findById(id)
                .map(GitRepositoryMapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public List<GitRepository> findAll() {
        return repositoryJpaRepository.findAll()
                .stream()
                .map(GitRepositoryMapper::toDomain)
                .toList();
    }

    @Override
    public boolean existsById(UUID id) {
        return repositoryJpaRepository.existsById(id);
    }

    @Override
    public void deleteById(UUID id) {
        repositoryJpaRepository.deleteById(id);
    }
}
