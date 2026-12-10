package de.tda.repository.application;

import de.tda.repository.application.port.GitRepositoryRevisionPersistencePort;
import de.tda.repository.domain.exception.GitRepositoryRevisionNotFoundException;
import de.tda.repository.domain.model.GitRepositoryRevision;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class GetGitRepositoryRevisionByIdUseCase {

    private final GitRepositoryRevisionPersistencePort revisionPersistencePort;

    public GetGitRepositoryRevisionByIdUseCase(
            GitRepositoryRevisionPersistencePort revisionPersistencePort
    ) {
        this.revisionPersistencePort = revisionPersistencePort;
    }

    @Transactional(readOnly = true)
    public GitRepositoryRevision getById(UUID revisionId) {
        return revisionPersistencePort.findById(revisionId)
                .orElseThrow(() ->
                        new GitRepositoryRevisionNotFoundException(revisionId)
                );
    }
}
