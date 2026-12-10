package de.tda.repository.infrastructure.persistence.adapter;

import de.tda.repository.application.port.GitRepositoryRevisionPersistencePort;
import de.tda.repository.domain.model.GitRepositoryRevision;
import de.tda.repository.infrastructure.persistence.GitRepositoryRevisionJpaRepository;
import de.tda.repository.infrastructure.persistence.mapper.GitRepositoryRevisionMapper;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
@Transactional
public class GitRepositoryRevisionPersistenceAdapter
        implements GitRepositoryRevisionPersistencePort {

    private final GitRepositoryRevisionJpaRepository jpaRepository;

    public GitRepositoryRevisionPersistenceAdapter(
            GitRepositoryRevisionJpaRepository jpaRepository
    ) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public GitRepositoryRevision save(GitRepositoryRevision revision) {
        return GitRepositoryRevisionMapper.toDomain(
                jpaRepository.save(
                        GitRepositoryRevisionMapper.toEntity(revision)
                )
        );
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<GitRepositoryRevision> findById(UUID id) {
        return jpaRepository.findById(id)
                .map(GitRepositoryRevisionMapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<GitRepositoryRevision> findByRepositoryIdAndCommitHash(
            UUID repositoryId,
            String commitHash
    ) {
        return jpaRepository.findByRepositoryIdAndCommitHash(
                        repositoryId,
                        commitHash
                )
                .map(GitRepositoryRevisionMapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public List<GitRepositoryRevision> findAllByRepositoryId(
            UUID repositoryId
    ) {
        return jpaRepository.findAllByRepositoryId(repositoryId)
                .stream()
                .map(GitRepositoryRevisionMapper::toDomain)
                .toList();
    }
}
