package de.tda.indexing.application;

import de.tda.indexing.application.port.JavaSourceAnalysisPersistencePort;
import de.tda.indexing.domain.model.JavaSourceAnalysis;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class GetJavaSourceAnalysesUseCase {

    private final JavaSourceAnalysisPersistencePort persistencePort;

    public GetJavaSourceAnalysesUseCase(
            JavaSourceAnalysisPersistencePort persistencePort
    ) {
        this.persistencePort = persistencePort;
    }

    @Transactional(readOnly = true)
    public List<JavaSourceAnalysis> execute(UUID revisionId) {
        return persistencePort.findAllByRevisionId(revisionId);
    }
}
