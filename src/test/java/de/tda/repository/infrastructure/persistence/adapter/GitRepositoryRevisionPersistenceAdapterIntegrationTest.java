package de.tda.repository.infrastructure.persistence.adapter;

import de.tda.repository.application.port.GitRepositoryPersistencePort;
import de.tda.repository.application.port.GitRepositoryRevisionPersistencePort;
import de.tda.repository.domain.model.GitRepository;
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

import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Testcontainers
class GitRepositoryRevisionPersistenceAdapterIntegrationTest {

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
    private GitRepositoryRevisionPersistencePort revisionPersistencePort;

    @Autowired
    private GitRepositoryPersistencePort repositoryPersistencePort;

    @Test
    void shouldSaveAndFindRevision() {
        GitRepository repository = createAndSaveRepository();

        UUID revisionId = UUID.randomUUID();
        CommitHash commitHash = new CommitHash(
                "a1b2c3d4e5f6789012345678901234567890abcd"
        );

        GitRepositoryRevision revision = createRevision(
                revisionId,
                repository.getId(),
                commitHash,
                "main"
        );

        GitRepositoryRevision savedRevision =
                revisionPersistencePort.save(revision);

        assertThat(savedRevision.getId()).isEqualTo(revisionId);

        Optional<GitRepositoryRevision> result =
                revisionPersistencePort.findById(revisionId);

        assertThat(result).isPresent();
        assertThat(result.get().getRepositoryId())
                .isEqualTo(repository.getId());
        assertThat(result.get().getCommitHash().value())
                .isEqualTo(commitHash.value());
        assertThat(result.get().getBranchName())
                .isEqualTo("main");
        assertThat(
                Duration.between(
                        revision.getIndexedAt(),
                        result.get().getIndexedAt()
                ).abs()
        ).isLessThanOrEqualTo(Duration.ofNanos(1_000));
    }

    @Test
    void shouldReturnEmptyWhenRevisionDoesNotExist() {
        UUID id = UUID.randomUUID();

        Optional<GitRepositoryRevision> result =
                revisionPersistencePort.findById(id);

        assertThat(result).isEmpty();
    }

    @Test
    void shouldFindRevisionByRepositoryIdAndCommitHash() {
        GitRepository repository = createAndSaveRepository();

        CommitHash commitHash = new CommitHash(
                "b1b2c3d4e5f6789012345678901234567890abcd"
        );

        GitRepositoryRevision revision = createRevision(
                UUID.randomUUID(),
                repository.getId(),
                commitHash,
                "develop"
        );

        revisionPersistencePort.save(revision);

        Optional<GitRepositoryRevision> result =
                revisionPersistencePort.findByRepositoryIdAndCommitHash(
                        repository.getId(),
                        commitHash.value()
                );

        assertThat(result).isPresent();
        assertThat(result.get().getId()).isEqualTo(revision.getId());
        assertThat(result.get().getCommitHash().value())
                .isEqualTo(commitHash.value());
    }

    @Test
    void shouldReturnAllRevisionsForRepository() {
        GitRepository repository = createAndSaveRepository();

        GitRepositoryRevision revision1 = createRevision(
                UUID.randomUUID(),
                repository.getId(),
                new CommitHash(
                        "c1b2c3d4e5f6789012345678901234567890abcd"
                ),
                "main"
        );

        GitRepositoryRevision revision2 = createRevision(
                UUID.randomUUID(),
                repository.getId(),
                new CommitHash(
                        "d1b2c3d4e5f6789012345678901234567890abcd"
                ),
                "main"
        );

        revisionPersistencePort.save(revision1);
        revisionPersistencePort.save(revision2);

        List<GitRepositoryRevision> result =
                revisionPersistencePort.findAllByRepositoryId(
                        repository.getId()
                );

        assertThat(result)
                .extracting(GitRepositoryRevision::getId)
                .containsExactlyInAnyOrder(
                        revision1.getId(),
                        revision2.getId()
                );

        assertThat(result)
                .extracting(revision -> revision.getCommitHash().value())
                .contains(
                        revision1.getCommitHash().value(),
                        revision2.getCommitHash().value()
                );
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

    private GitRepositoryRevision createRevision(
            UUID id,
            UUID repositoryId,
            CommitHash commitHash,
            String branchName
    ) {
        return new GitRepositoryRevision(
                id,
                repositoryId,
                commitHash,
                branchName,
                Instant.now()
        );
    }
}
