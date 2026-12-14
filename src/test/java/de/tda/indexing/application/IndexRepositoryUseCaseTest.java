package de.tda.indexing.application;

import de.tda.indexing.application.port.JavaSourceAnalysisPersistencePort;
import de.tda.indexing.application.port.JavaSourceParserPort;
import de.tda.indexing.application.port.SourceFileDiscoveryPort;
import de.tda.indexing.application.port.SourceFileMetadataPort;
import de.tda.repository.application.CloneGitRepositoryUseCase;
import de.tda.repository.application.RegisterGitRepositoryRevisionUseCase;
import de.tda.repository.application.port.GitOperationsPort;
import de.tda.repository.application.port.GitRepositoryFilePersistencePort;
import de.tda.repository.domain.model.GitRepositoryFile;
import de.tda.repository.domain.model.GitRepositoryRevision;
import de.tda.repository.domain.valueobject.CommitHash;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.InOrder;

import java.nio.file.Path;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

class IndexRepositoryUseCaseTest {

    @TempDir
    Path tempDirectory;

    @Test
    void shouldOrchestrateRepositoryIndexingSteps() {

        UUID repositoryId = UUID.randomUUID();
        Path repositoryDirectory = tempDirectory.resolve("repository");

        String commitHashValue =
                "a1b2c3d4e5f6789012345678901234567890abcd";

        String branchName = "main";

        GitRepositoryRevision revision = new GitRepositoryRevision(
                UUID.randomUUID(),
                repositoryId,
                new CommitHash(commitHashValue),
                branchName,
                Instant.now()
        );

        List<Path> discoveredFiles = List.of(
                Path.of("src/main/java/Application.java"),
                Path.of("src/main/java/Service.java")
        );

        CloneGitRepositoryUseCase cloneUseCase =
                mock(CloneGitRepositoryUseCase.class);

        JavaSourceParserPort javaSourceParserPort = mock(JavaSourceParserPort.class);

        GitOperationsPort gitOperationsPort =
                mock(GitOperationsPort.class);

        GitRepositoryFilePersistencePort filePersistencePort =
                mock(GitRepositoryFilePersistencePort.class);

        RegisterGitRepositoryRevisionUseCase registerUseCase =
                mock(RegisterGitRepositoryRevisionUseCase.class);

        SourceFileDiscoveryPort sourceFileDiscoveryPort =
                mock(SourceFileDiscoveryPort.class);

        SourceFileMetadataPort sourceFileMetadataPort =
                mock(SourceFileMetadataPort.class);

        JavaSourceAnalysisPersistencePort javaSourceAnalysisPersistencePort =
                mock(JavaSourceAnalysisPersistencePort.class);

        when(cloneUseCase.execute(repositoryId))
                .thenReturn(repositoryDirectory);

        when(gitOperationsPort.resolveHeadCommit(repositoryDirectory))
                .thenReturn(commitHashValue);

        when(gitOperationsPort.resolveHeadBranch(repositoryDirectory))
                .thenReturn(branchName);

        when(registerUseCase.register(
                repositoryId,
                new CommitHash(commitHashValue),
                branchName
        )).thenReturn(revision);

        when(sourceFileDiscoveryPort.discoverJavaFiles(repositoryDirectory))
                .thenReturn(discoveredFiles);

        when(sourceFileMetadataPort.calculateSha256(
                repositoryDirectory,
                discoveredFiles.get(0)
        )).thenReturn("a".repeat(64));

        when(sourceFileMetadataPort.calculateSha256(
                repositoryDirectory,
                discoveredFiles.get(1)
        )).thenReturn("b".repeat(64));

        when(sourceFileMetadataPort.getFileSize(
                repositoryDirectory,
                discoveredFiles.get(0)
        )).thenReturn(100L);

        when(sourceFileMetadataPort.getFileSize(
                repositoryDirectory,
                discoveredFiles.get(1)
        )).thenReturn(200L);

        AtomicReference<List<GitRepositoryFile>> capturedFiles =
                new AtomicReference<>();

        when(filePersistencePort.saveAll(anyList()))
                .thenAnswer(invocation -> {
                    List<GitRepositoryFile> files = invocation.getArgument(0);
                    capturedFiles.set(files);
                    return files;
                });

        IndexRepositoryUseCase indexRepositoryUseCase =
                new IndexRepositoryUseCase(
                        cloneUseCase,
                        javaSourceParserPort,
                        gitOperationsPort,
                        filePersistencePort,
                        registerUseCase,
                        sourceFileDiscoveryPort,
                        sourceFileMetadataPort,
                        javaSourceAnalysisPersistencePort
                );

        List<Path> result =
                indexRepositoryUseCase.execute(repositoryId);

        List<GitRepositoryFile> savedFiles = capturedFiles.get();

        assertThat(savedFiles).hasSize(2);

        assertThat(savedFiles)
                .extracting(GitRepositoryFile::getRepositoryId)
                .containsOnly(repositoryId);

        assertThat(savedFiles)
                .extracting(GitRepositoryFile::getRevisionId)
                .containsOnly(revision.getId());

        assertThat(savedFiles)
                .extracting(GitRepositoryFile::getPath)
                .containsExactly(
                        "src/main/java/Application.java",
                        "src/main/java/Service.java"
                );

        assertThat(savedFiles)
                .extracting(GitRepositoryFile::getContentHash)
                .containsExactly(
                        "a".repeat(64),
                        "b".repeat(64)
                );

        assertThat(savedFiles)
                .extracting(GitRepositoryFile::getSizeBytes)
                .containsExactly(100L, 200L);

        assertThat(result).isEqualTo(discoveredFiles);

        InOrder order = inOrder(
                cloneUseCase,
                gitOperationsPort,
                registerUseCase,
                sourceFileDiscoveryPort,
                sourceFileMetadataPort,
                filePersistencePort
        );

        order.verify(cloneUseCase).execute(repositoryId);

        order.verify(gitOperationsPort)
                .resolveHeadCommit(repositoryDirectory);

        order.verify(gitOperationsPort)
                .resolveHeadBranch(repositoryDirectory);

        order.verify(registerUseCase).register(
                repositoryId,
                new CommitHash(commitHashValue),
                branchName
        );

        order.verify(sourceFileDiscoveryPort)
                .discoverJavaFiles(repositoryDirectory);

        order.verify(sourceFileMetadataPort)
                .calculateSha256(repositoryDirectory, discoveredFiles.get(0));

        order.verify(sourceFileMetadataPort)
                .getFileSize(repositoryDirectory, discoveredFiles.get(0));

        order.verify(sourceFileMetadataPort)
                .calculateSha256(repositoryDirectory, discoveredFiles.get(1));

        order.verify(sourceFileMetadataPort)
                .getFileSize(repositoryDirectory, discoveredFiles.get(1));

        order.verify(filePersistencePort).saveAll(anyList());
    }
}
