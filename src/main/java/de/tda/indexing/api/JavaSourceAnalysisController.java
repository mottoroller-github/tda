package de.tda.indexing.api;

import de.tda.indexing.application.GetJavaSourceAnalysesUseCase;
import de.tda.indexing.domain.model.JavaSourceAnalysis;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/repositories/{repositoryId}/revisions/{revisionId}/analyses")
public class JavaSourceAnalysisController {

    private final GetJavaSourceAnalysesUseCase getJavaSourceAnalysesUseCase;

    public JavaSourceAnalysisController(
            GetJavaSourceAnalysesUseCase getJavaSourceAnalysesUseCase
    ) {
        this.getJavaSourceAnalysesUseCase = getJavaSourceAnalysesUseCase;
    }

    @GetMapping
    public ResponseEntity<List<JavaSourceAnalysis>> getAnalyses(
            @PathVariable UUID repositoryId,
            @PathVariable UUID revisionId
    ) {
        List<JavaSourceAnalysis> analyses =
                getJavaSourceAnalysesUseCase.execute(revisionId);

        return ResponseEntity.ok(analyses);
    }
}
