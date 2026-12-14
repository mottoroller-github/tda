package de.tda.indexing.infrastructure.persistence.adapter;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import de.tda.indexing.application.port.JavaSourceAnalysisPersistencePort;
import de.tda.indexing.domain.model.JavaSourceAnalysis;
import de.tda.indexing.infrastructure.persistence.JavaSourceAnalysisJpaRepository;
import de.tda.indexing.infrastructure.persistence.entity.JavaSourceAnalysisEntity;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class JavaSourceAnalysisPersistenceAdapter implements JavaSourceAnalysisPersistencePort {

    private final JavaSourceAnalysisJpaRepository repository;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public JavaSourceAnalysisPersistenceAdapter(JavaSourceAnalysisJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional
    public void save(UUID repositoryId, UUID revisionId, UUID fileId, JavaSourceAnalysis analysis) {
        if (analysis == null) {
            throw new IllegalArgumentException("Java source analysis must not be null");
        }

        JavaSourceAnalysisEntity entity = new JavaSourceAnalysisEntity(UUID.randomUUID(), repositoryId, revisionId,
                fileId, analysis.packageName(), toJson(analysis.imports()), toJson(analysis.classes()),
                toJson(analysis.interfaces()), toJson(analysis.enums()), toJson(analysis.methods()));

        repository.save(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<JavaSourceAnalysis> findByFileId(UUID fileId) {
        return repository.findByFileId(fileId).map(this::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public List<JavaSourceAnalysis> findAllByRevisionId(UUID revisionId) {
        return repository.findAllByRevisionId(revisionId).stream().map(this::toDomain).toList();
    }

    private JavaSourceAnalysis toDomain(JavaSourceAnalysisEntity entity) {
        return new JavaSourceAnalysis(entity.getPackageName(), fromJson(entity.getImports()),
                fromJson(entity.getClasses()), fromJson(entity.getInterfaces()), fromJson(entity.getEnums()),
                fromJson(entity.getMethods()));
    }

    private String toJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Failed to serialize Java source analysis", exception);
        }
    }

    private List<String> fromJson(String value) {
        try {
            return objectMapper.readValue(value, new TypeReference<List<String>>() {});
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Failed to deserialize Java source analysis", exception);
        }
    }
}
