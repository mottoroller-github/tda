package de.tda.repository.application;

import de.tda.repository.application.port.GitRepositoryPersistencePort;
import de.tda.repository.domain.model.GitRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class GetAllGitRepositoriesUseCase {

    private final GitRepositoryPersistencePort persistencePort;

    public GetAllGitRepositoriesUseCase(
            GitRepositoryPersistencePort persistencePort
    ) {
        this.persistencePort = persistencePort;
    }

    @Transactional(readOnly = true)
    public List<GitRepository> getAll() {
        return persistencePort.findAll();
    }
}
