package de.tda.repository.api;

import de.tda.indexing.application.IndexRepositoryUseCase;
import de.tda.repository.api.dto.GitRepositoryResponse;
import de.tda.repository.api.dto.RegisterGitRepositoryRequest;
import de.tda.repository.application.GetAllGitRepositoriesUseCase;
import de.tda.repository.application.GetGitRepositoryUseCase;
import de.tda.repository.application.RegisterGitRepositoryUseCase;
import de.tda.repository.domain.model.GitRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.nio.file.Path;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/repositories")
public class GitRepositoryController {

    private final RegisterGitRepositoryUseCase registerGitRepositoryUseCase;
    private final GetGitRepositoryUseCase getGitRepositoryUseCase;
    private final GetAllGitRepositoriesUseCase getAllGitRepositoriesUseCase;
    private final IndexRepositoryUseCase indexRepositoryUseCase;

    public GitRepositoryController(
            RegisterGitRepositoryUseCase registerGitRepositoryUseCase,
            GetGitRepositoryUseCase getGitRepositoryUseCase,
            GetAllGitRepositoriesUseCase getAllGitRepositoriesUseCase,
            IndexRepositoryUseCase indexRepositoryUseCase
    ) {
        this.registerGitRepositoryUseCase = registerGitRepositoryUseCase;
        this.getGitRepositoryUseCase = getGitRepositoryUseCase;
        this.getAllGitRepositoriesUseCase = getAllGitRepositoriesUseCase;
        this.indexRepositoryUseCase = indexRepositoryUseCase;
    }

    @PostMapping
    public ResponseEntity<GitRepositoryResponse> registerRepository(
            @Valid @RequestBody RegisterGitRepositoryRequest request) {
        GitRepository repository = registerGitRepositoryUseCase.register(
                request.cloneUrl(),
                request.displayName(),
                request.defaultBranch()
        );

        GitRepositoryResponse response = GitRepositoryResponse.from(repository);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<GitRepositoryResponse> getRepositoryById(@PathVariable UUID id) {
        GitRepository repository = getGitRepositoryUseCase.getById(id);
        GitRepositoryResponse response = GitRepositoryResponse.from(repository);

        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<GitRepositoryResponse>> getAllRepositories() {
        List<GitRepositoryResponse> responses = getAllGitRepositoriesUseCase.getAll()
                .stream()
                .map(GitRepositoryResponse::from)
                .toList();

        return ResponseEntity.ok(responses);
    }

    @PostMapping("/{id}/index")
    public ResponseEntity<List<String>> indexRepository(@PathVariable UUID id) {
        List<String> indexedFiles = indexRepositoryUseCase.execute(id)
                .stream()
                .map(Path::toString)
                .toList();

        return ResponseEntity.ok(indexedFiles);
    }
}
