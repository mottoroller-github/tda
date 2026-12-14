package de.tda.indexing.infrastructure.persistence;

import de.tda.indexing.infrastructure.persistence.entity.JavaSourceAnalysisEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface JavaSourceAnalysisJpaRepository extends JpaRepository<JavaSourceAnalysisEntity, UUID> {

    Optional<JavaSourceAnalysisEntity> findByFileId(UUID fileId);

    List<JavaSourceAnalysisEntity> findAllByRevisionId(UUID revisionId);
}
