package de.tda.repository.infrastructure.persistence.adapter;

import de.tda.repository.application.port.GitRepositoryFilePersistencePort;
import de.tda.repository.domain.model.GitRepositoryFile;
import de.tda.repository.infrastructure.persistence.GitRepositoryFileJpaRepository;
import de.tda.repository.infrastructure.persistence.entity.GitRepositoryFileEntity;
import de.tda.repository.infrastructure.persistence.mapper.GitRepositoryFileMapper;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Repository
@Transactional
public class GitRepositoryFilePersistenceAdapter
        implements GitRepositoryFilePersistencePort {

    private final GitRepositoryFileJpaRepository jpaRepository;

    public GitRepositoryFilePersistenceAdapter(
            GitRepositoryFileJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public GitRepositoryFile save(GitRepositoryFile file) {
        GitRepositoryFileEntity entity = GitRepositoryFileMapper.toEntity(file);

        return GitRepositoryFileMapper.toDomain(
                jpaRepository.save(entity)
        );
    }

    @Override
    public List<GitRepositoryFile> saveAll(List<GitRepositoryFile> files) {
        List<GitRepositoryFileEntity> entities = files.stream()
                .map(GitRepositoryFileMapper::toEntity)
                .toList();

        return jpaRepository.saveAll(entities).stream()
                .map(GitRepositoryFileMapper::toDomain)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<GitRepositoryFile> findAllByRevisionId(UUID revisionId) {
        return jpaRepository.findAllByRevisionId(revisionId).stream()
                .map(GitRepositoryFileMapper::toDomain)
                .toList();
    }
}
