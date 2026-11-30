package de.tda.repository.application;

import de.tda.repository.application.port.GitRepositoryPersistencePort;
import de.tda.repository.domain.exception.GitRepositoryRegistrationException;
import de.tda.repository.domain.model.GitRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class RegisterGitRepositoryUseCaseTest {

    private GitRepositoryPersistencePort persistencePort;
    private RegisterGitRepositoryUseCase useCase;

    @BeforeEach
    void setUp() {
        persistencePort = mock(GitRepositoryPersistencePort.class);
        useCase = new RegisterGitRepositoryUseCase(persistencePort);

        when(persistencePort.save(any(GitRepository.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void shouldRegisterRepository() {
        GitRepository result = useCase.register(
                "https://github.com/example/project.git",
                "Example Project",
                "main"
        );

        assertThat(result.getId()).isNotNull();
        assertThat(result.getCloneUrl())
                .isEqualTo("https://github.com/example/project.git");
        assertThat(result.getDisplayName())
                .isEqualTo("Example Project");
        assertThat(result.getDefaultBranch())
                .isEqualTo("main");
        assertThat(result.getCreatedAt()).isNotNull();
        assertThat(result.getUpdatedAt()).isNotNull();

        verify(persistencePort).save(any(GitRepository.class));
    }

    @Test
    void shouldGenerateUniqueIdsForRegisteredRepositories() {
        GitRepository first = useCase.register(
                "https://github.com/example/first.git",
                "First",
                "main"
        );

        GitRepository second = useCase.register(
                "https://github.com/example/second.git",
                "Second",
                "main"
        );

        assertThat(first.getId()).isNotEqualTo(second.getId());
    }

    @Test
    void shouldRejectBlankCloneUrl() {
        assertThatThrownBy(() ->
                useCase.register(" ", "Project", "main")
        )
                .isInstanceOf(GitRepositoryRegistrationException.class)
                .hasMessage("Clone URL must not be blank");

        verify(persistencePort, never()).save(any());
    }

    @Test
    void shouldRejectNonHttpsCloneUrl() {
        assertThatThrownBy(() ->
                useCase.register(
                        "http://github.com/example/project.git",
                        "Project",
                        "main"
                )
        )
                .isInstanceOf(GitRepositoryRegistrationException.class)
                .hasMessage("Clone URL must be a valid HTTPS URL");

        verify(persistencePort, never()).save(any());
    }

    @Test
    void shouldRejectCloneUrlWithUserInfo() {
        assertThatThrownBy(() ->
                useCase.register(
                        "https://user:password@github.com/example/project.git",
                        "Project",
                        "main"
                )
        )
                .isInstanceOf(GitRepositoryRegistrationException.class)
                .hasMessage("Clone URL must be a valid HTTPS URL");

        verify(persistencePort, never()).save(any());
    }

    @Test
    void shouldRejectBlankDisplayName() {
        assertThatThrownBy(() ->
                useCase.register(
                        "https://github.com/example/project.git",
                        " ",
                        "main"
                )
        )
                .isInstanceOf(GitRepositoryRegistrationException.class)
                .hasMessage("Display name must not be blank");

        verify(persistencePort, never()).save(any());
    }

    @Test
    void shouldRejectBlankDefaultBranch() {
        assertThatThrownBy(() ->
                useCase.register(
                        "https://github.com/example/project.git",
                        "Project",
                        " "
                )
        )
                .isInstanceOf(GitRepositoryRegistrationException.class)
                .hasMessage("Default branch must not be blank");

        verify(persistencePort, never()).save(any());
    }

    @Test
    void shouldTrimInputValues() {
        GitRepository result = useCase.register(
                "  https://github.com/example/project.git  ",
                "  Example Project  ",
                "  main  "
        );

        assertThat(result.getCloneUrl())
                .isEqualTo("https://github.com/example/project.git");
        assertThat(result.getDisplayName())
                .isEqualTo("Example Project");
        assertThat(result.getDefaultBranch())
                .isEqualTo("main");
    }
}
