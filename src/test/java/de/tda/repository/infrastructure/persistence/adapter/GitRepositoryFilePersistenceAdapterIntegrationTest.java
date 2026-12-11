package de.tda.repository.infrastructure.persistence.adapter;

import de.tda.repository.application.port.GitRepositoryFilePersistencePort;
import de.tda.repository.application.port.GitRepositoryPersistencePort;
import de.tda.repository.application.port.GitRepositoryRevisionPersistencePort;
import de.tda.repository.domain.model.GitRepository;
import de.tda.repository.domain.model.GitRepositoryFile;
import de.tda.repository.domain.model.GitRepositoryRevision;
import de.tda.repository.domain.valueobject.CommitHash;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Testcontainers
class GitRepositoryFilePersistenceAdapterIntegrationTest {

    @Container
    static final GenericContainer<?> POSTGRES_CONTAINER =
            new GenericContainer<>(
                    DockerImageName.parse("pgvector/pgvector:pg17")
            )
                    .withExposedPorts(5432)
                    .withEnv("POSTGRES_DB", "tda")
                    .withEnv("POSTGRES_USER", "tda")
                    .withEnv("POSTGRES_PASSWORD", "tda_test_password");

    @DynamicPropertySource
    static void configureDatabase(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", () ->
                "jdbc:postgresql://"
                        + POSTGRES_CONTAINER.getHost()
                        + ":"
                        + POSTGRES_CONTAINER.getMappedPort(5432)
                        + "/tda"
        );

        registry.add("spring.datasource.username", () -> "tda");
        registry.add("spring.datasource.password", () -> "tda_test_password");
    }

    @Autowired
    private GitRepositoryFilePersistencePort filePersistencePort;

    @Autowired
    private GitRepositoryRevisionPersistencePort revisionPersistencePort;

    @Autowired
    private GitRepositoryPersistencePort repositoryPersistencePort;

    @Test
    void shouldSaveAndFindRepositoryFile() {

        GitRepository repository = createAndSaveRepository();
        GitRepositoryRevision revision = createAndSaveRevision(repository);

        GitRepositoryFile file = createFile(
                UUID.randomUUID(),
                repository.getId(),
                revision.getId(),
                "src/main/java/Application.java",
                "a".repeat(64),
                "JAVA",
                1024
        );

        GitRepositoryFile savedFile =
                filePersistencePort.save(file);

        assertThat(savedFile.getId()).isEqualTo(file.getId());

        List<GitRepositoryFile> result =
                filePersistencePort.findAllByRevisionId(revision.getId());

        assertThat(result)
                .hasSize(1);

        assertThat(result.getFirst().getPath())
                .isEqualTo("src/main/java/Application.java");

        assertThat(result.getFirst().getContentHash())
                .isEqualTo("a".repeat(64));

        assertThat(result.getFirst().getLanguage())
                .isEqualTo("JAVA");

        assertThat(result.getFirst().getSizeBytes())
                .isEqualTo(1024);
    }

    @Test
    void shouldSaveAllRepositoryFiles() {

        GitRepository repository = createAndSaveRepository();
        GitRepositoryRevision revision = createAndSaveRevision(repository);

        GitRepositoryFile file1 = createFile(
                UUID.randomUUID(),
                repository.getId(),
                revision.getId(),
                "src/main/java/Application.java",
                "b".repeat(64),
                "JAVA",
                1024
        );

        GitRepositoryFile file2 = createFile(
                UUID.randomUUID(),
                repository.getId(),
                revision.getId(),
                "src/main/java/Service.java",
                "c".repeat(64),
                "JAVA",
                2048
        );

        List<GitRepositoryFile> savedFiles =
                filePersistencePort.saveAll(List.of(file1, file2));

        assertThat(savedFiles)
                .hasSize(2);

        List<GitRepositoryFile> result =
                filePersistencePort.findAllByRevisionId(revision.getId());

        assertThat(result)
                .extracting(GitRepositoryFile::getPath)
                .containsExactlyInAnyOrder(
                        "src/main/java/Application.java",
                        "src/main/java/Service.java"
                );
    }

    @Test
    void shouldReturnEmptyListWhenRevisionHasNoFiles() {

        List<GitRepositoryFile> result =
                filePersistencePort.findAllByRevisionId(UUID.randomUUID());

        assertThat(result).isEmpty();
    }

    private GitRepository createAndSaveRepository() {

        UUID id = UUID.randomUUID();
        Instant now = Instant.now();

        GitRepository repository = new GitRepository(
                id,
                "https://github.com/example/project-" + id + ".git",
                "Integration Test Repository",
                "main",
                now,
                now
        );

        return repositoryPersistencePort.save(repository);
    }

    private GitRepositoryRevision createAndSaveRevision(
            GitRepository repository) {

        GitRepositoryRevision revision =
                new GitRepositoryRevision(
                        UUID.randomUUID(),
                        repository.getId(),
                        new CommitHash(
                                "a1b2c3d4e5f6789012345678901234567890abcd"
                        ),
                        "main",
                        Instant.now()
                );

        return revisionPersistencePort.save(revision);
    }

    private GitRepositoryFile createFile(
            UUID id,
            UUID repositoryId,
            UUID revisionId,
            String path,
            String contentHash,
            String language,
            long sizeBytes) {

        return new GitRepositoryFile(
                id,
                repositoryId,
                revisionId,
                path,
                contentHash,
                language,
                sizeBytes
        );
    }
}
