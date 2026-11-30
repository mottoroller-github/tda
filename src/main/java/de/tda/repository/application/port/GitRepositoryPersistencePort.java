package de.tda.repository.application.port;

import de.tda.repository.domain.model.GitRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface GitRepositoryPersistencePort {

    GitRepository save(GitRepository repository);

    Optional<GitRepository> findById(UUID id);

    List<GitRepository> findAll();

    boolean existsById(UUID id);

    void deleteById(UUID id);
}
