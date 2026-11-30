package de.tda.repository.infrastructure.persistence.adapter;

import de.tda.repository.application.port.GitRepositoryPersistencePort;
import de.tda.repository.domain.model.GitRepository;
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
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Testcontainers
class GitRepositoryPersistenceAdapterIntegrationTest {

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
    private GitRepositoryPersistencePort persistencePort;

    @Test
    void shouldSaveAndFindRepository() {
        UUID id = UUID.randomUUID();

        GitRepository repository = createRepository(id);

        GitRepository savedRepository = persistencePort.save(repository);

        assertThat(savedRepository.getId()).isEqualTo(id);

        Optional<GitRepository> result = persistencePort.findById(id);

        assertThat(result).isPresent();
        assertThat(result.get().getCloneUrl())
                .isEqualTo(repository.getCloneUrl());
        assertThat(result.get().getDisplayName())
                .isEqualTo(repository.getDisplayName());
        assertThat(result.get().getDefaultBranch())
                .isEqualTo(repository.getDefaultBranch());
    }

    @Test
    void shouldReturnEmptyWhenRepositoryDoesNotExist() {
        UUID id = UUID.randomUUID();

        Optional<GitRepository> result = persistencePort.findById(id);

        assertThat(result).isEmpty();
    }

    @Test
    void shouldCheckIfRepositoryExists() {
        UUID id = UUID.randomUUID();

        persistencePort.save(createRepository(id));

        assertThat(persistencePort.existsById(id)).isTrue();
        assertThat(persistencePort.existsById(UUID.randomUUID())).isFalse();
    }

    @Test
    void shouldDeleteRepository() {
        UUID id = UUID.randomUUID();

        persistencePort.save(createRepository(id));

        assertThat(persistencePort.existsById(id)).isTrue();

        persistencePort.deleteById(id);

        assertThat(persistencePort.existsById(id)).isFalse();
        assertThat(persistencePort.findById(id)).isEmpty();
    }

    private GitRepository createRepository(UUID id) {
        Instant now = Instant.now();

        return new GitRepository(
                id,
                "https://github.com/example/project-" + id + ".git",
                "Example Project",
                "main",
                now,
                now
        );
    }

    @Test
    void shouldFindAllRepositories() {
        Instant now = Instant.now();

        GitRepository repository1 = new GitRepository(
                UUID.randomUUID(),
                "https://github.com/example/project-one-" + UUID.randomUUID() + ".git",
                "Project One",
                "main",
                now,
                now
        );

        GitRepository repository2 = new GitRepository(
                UUID.randomUUID(),
                "https://github.com/example/project-two-" + UUID.randomUUID() + ".git",
                "Project Two",
                "develop",
                now,
                now
        );

        persistencePort.save(repository1);
        persistencePort.save(repository2);

        List<GitRepository> result = persistencePort.findAll();

        assertThat(result)
                .extracting(GitRepository::getId)
                .contains(repository1.getId(), repository2.getId());

        assertThat(result)
                .extracting(GitRepository::getDisplayName)
                .contains("Project One", "Project Two");
    }
}
