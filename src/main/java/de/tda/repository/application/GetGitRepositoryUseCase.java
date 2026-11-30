package de.tda.repository.application;

import de.tda.repository.application.port.GitRepositoryPersistencePort;
import de.tda.repository.domain.exception.GitRepositoryNotFoundException;
import de.tda.repository.domain.model.GitRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class GetGitRepositoryUseCase {

    private final GitRepositoryPersistencePort persistencePort;

    public GetGitRepositoryUseCase(
            GitRepositoryPersistencePort persistencePort
    ) {
        this.persistencePort = persistencePort;
    }

    @Transactional(readOnly = true)
    public GitRepository getById(UUID id) {
        return persistencePort.findById(id)
                .orElseThrow(() -> new GitRepositoryNotFoundException(id));
    }
}
