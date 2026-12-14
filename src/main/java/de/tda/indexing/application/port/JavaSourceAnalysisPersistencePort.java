package de.tda.indexing.application.port;

import de.tda.indexing.domain.model.JavaSourceAnalysis;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface JavaSourceAnalysisPersistencePort {

    void save(
            UUID repositoryId,
            UUID revisionId,
            UUID fileId,
            JavaSourceAnalysis analysis
    );

    Optional<JavaSourceAnalysis> findByFileId(UUID fileId);

    List<JavaSourceAnalysis> findAllByRevisionId(UUID revisionId);
}
