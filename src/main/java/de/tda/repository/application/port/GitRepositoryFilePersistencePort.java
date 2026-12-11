package de.tda.repository.application.port;

import de.tda.repository.domain.model.GitRepositoryFile;

import java.util.List;
import java.util.UUID;

public interface GitRepositoryFilePersistencePort {

    GitRepositoryFile save(GitRepositoryFile file);

    List<GitRepositoryFile> saveAll(List<GitRepositoryFile> files);

    List<GitRepositoryFile> findAllByRevisionId(UUID revisionId);
}
