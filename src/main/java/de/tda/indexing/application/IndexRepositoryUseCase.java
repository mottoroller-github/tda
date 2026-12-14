package de.tda.indexing.application;

import de.tda.indexing.application.port.JavaSourceAnalysisPersistencePort;
import de.tda.indexing.application.port.JavaSourceParserPort;
import de.tda.indexing.application.port.SourceFileDiscoveryPort;
import de.tda.indexing.application.port.SourceFileMetadataPort;
import de.tda.indexing.domain.model.JavaSourceAnalysis;
import de.tda.repository.application.CloneGitRepositoryUseCase;
import de.tda.repository.application.RegisterGitRepositoryRevisionUseCase;
import de.tda.repository.application.port.GitOperationsPort;
import de.tda.repository.application.port.GitRepositoryFilePersistencePort;
import de.tda.repository.domain.model.GitRepositoryFile;
import de.tda.repository.domain.model.GitRepositoryRevision;
import de.tda.repository.domain.valueobject.CommitHash;
import org.springframework.stereotype.Service;

import java.nio.file.Path;
import java.util.List;
import java.util.UUID;

@Service
public class IndexRepositoryUseCase {

    private final CloneGitRepositoryUseCase cloneGitRepositoryUseCase;
    private final JavaSourceParserPort javaSourceParserPort;
    private final GitOperationsPort gitOperationsPort;
    private final GitRepositoryFilePersistencePort gitRepositoryFilePersistencePort;
    private final RegisterGitRepositoryRevisionUseCase registerGitRepositoryRevisionUseCase;
    private final SourceFileDiscoveryPort sourceFileDiscoveryPort;
    private final SourceFileMetadataPort sourceFileMetadataPort;
    private final JavaSourceAnalysisPersistencePort javaSourceAnalysisPersistencePort;

    public IndexRepositoryUseCase(
            CloneGitRepositoryUseCase cloneGitRepositoryUseCase,
            JavaSourceParserPort javaSourceParserPort,
            GitOperationsPort gitOperationsPort,
            GitRepositoryFilePersistencePort gitRepositoryFilePersistencePort,
            RegisterGitRepositoryRevisionUseCase registerGitRepositoryRevisionUseCase,
            SourceFileDiscoveryPort sourceFileDiscoveryPort,
            SourceFileMetadataPort sourceFileMetadataPort,
            JavaSourceAnalysisPersistencePort javaSourceAnalysisPersistencePort
    ) {
        this.cloneGitRepositoryUseCase = cloneGitRepositoryUseCase;
        this.javaSourceParserPort = javaSourceParserPort;
        this.gitOperationsPort = gitOperationsPort;
        this.gitRepositoryFilePersistencePort = gitRepositoryFilePersistencePort;
        this.registerGitRepositoryRevisionUseCase = registerGitRepositoryRevisionUseCase;
        this.sourceFileDiscoveryPort = sourceFileDiscoveryPort;
        this.sourceFileMetadataPort = sourceFileMetadataPort;
        this.javaSourceAnalysisPersistencePort = javaSourceAnalysisPersistencePort;
    }

    public List<Path> execute(UUID repositoryId) {

        Path repositoryDirectory = cloneGitRepositoryUseCase.execute(repositoryId);

        String commitHashValue =
                gitOperationsPort.resolveHeadCommit(repositoryDirectory);

        CommitHash commitHash = new CommitHash(commitHashValue);

        String branchName =
                gitOperationsPort.resolveHeadBranch(repositoryDirectory);

        GitRepositoryRevision revision =
                registerGitRepositoryRevisionUseCase
                        .findByRepositoryIdAndCommitHash(repositoryId, commitHash)
                        .orElseGet(() ->
                                registerGitRepositoryRevisionUseCase.register(
                                        repositoryId,
                                        commitHash,
                                        branchName
                                )
                        );

        List<Path> javaFiles =
                sourceFileDiscoveryPort.discoverJavaFiles(repositoryDirectory);

        List<JavaSourceAnalysis> analyses = javaFiles.stream()
                .map(relativePath -> javaSourceParserPort.parse(
                        repositoryDirectory.resolve(relativePath)
                ))
                .toList();

        List<GitRepositoryFile> repositoryFiles = javaFiles.stream()
                .map(relativePath -> new GitRepositoryFile(
                        UUID.randomUUID(),
                        repositoryId,
                        revision.getId(),
                        relativePath.toString().replace('\\', '/'),
                        sourceFileMetadataPort.calculateSha256(
                                repositoryDirectory,
                                relativePath
                        ),
                        "JAVA",
                        sourceFileMetadataPort.getFileSize(
                                repositoryDirectory,
                                relativePath
                        )
                ))
                .toList();

        gitRepositoryFilePersistencePort.saveAll(repositoryFiles);

        for (int i = 0; i < repositoryFiles.size(); i++) {
            GitRepositoryFile file = repositoryFiles.get(i);
            JavaSourceAnalysis analysis = analyses.get(i);

            javaSourceAnalysisPersistencePort.save(
                    repositoryId,
                    revision.getId(),
                    file.getId(),
                    analysis
            );
        }

        return javaFiles;
    }
}
