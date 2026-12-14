package de.tda.repository.api;

import de.tda.indexing.application.IndexRepositoryUseCase;
import de.tda.repository.application.GetAllGitRepositoriesUseCase;
import de.tda.repository.application.GetGitRepositoryUseCase;
import de.tda.repository.application.RegisterGitRepositoryUseCase;
import de.tda.repository.domain.exception.GitRepositoryRegistrationException;
import de.tda.repository.domain.exception.GitRepositoryRevisionNotFoundException;
import de.tda.repository.domain.model.GitRepository;
import de.tda.shared.exception.GlobalExceptionHandler;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(GitRepositoryController.class)
@Import(GlobalExceptionHandler.class)
class GitRepositoryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RegisterGitRepositoryUseCase registerGitRepositoryUseCase;

    @MockitoBean
    private GetGitRepositoryUseCase getGitRepositoryUseCase;

    @MockitoBean
    private GetAllGitRepositoriesUseCase getAllGitRepositoriesUseCase;

    @MockitoBean
    private IndexRepositoryUseCase indexRepositoryUseCase;

    @Test
    void shouldRegisterRepository() throws Exception {
        UUID id = UUID.randomUUID();
        Instant now = Instant.now();

        GitRepository repository = new GitRepository(
                id,
                "https://github.com/example/project.git",
                "Project",
                "main",
                now,
                now
        );

        when(registerGitRepositoryUseCase.register(
                "https://github.com/example/project.git",
                "Project",
                "main"
        )).thenReturn(repository);

        mockMvc.perform(post("/api/v1/repositories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "cloneUrl": "https://github.com/example/project.git",
                                  "displayName": "Project",
                                  "defaultBranch": "main"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.displayName").value("Project"));
    }

    @Test
    void shouldRejectInvalidRequest() throws Exception {
        mockMvc.perform(post("/api/v1/repositories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "cloneUrl": "",
                                  "displayName": "",
                                  "defaultBranch": ""
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldRejectInvalidRepositoryRegistration() throws Exception {
        when(registerGitRepositoryUseCase.register(
                "http://example.com/repo.git",
                "Project",
                "main"
        )).thenThrow(new GitRepositoryRegistrationException(
                "Clone URL must be a valid HTTPS URL"
        ));

        mockMvc.perform(post("/api/v1/repositories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "cloneUrl": "http://example.com/repo.git",
                                  "displayName": "Project",
                                  "defaultBranch": "main"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title")
                        .value("Repository registration failed"));
    }

    @Test
    void shouldGetRepositoryById() throws Exception {
        UUID id = UUID.randomUUID();
        Instant now = Instant.now();

        GitRepository repository = new GitRepository(
                id,
                "https://github.com/example/project.git",
                "Project",
                "main",
                now,
                now
        );

        when(getGitRepositoryUseCase.getById(id))
                .thenReturn(repository);

        mockMvc.perform(get("/api/v1/repositories/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.cloneUrl")
                        .value("https://github.com/example/project.git"))
                .andExpect(jsonPath("$.displayName").value("Project"))
                .andExpect(jsonPath("$.defaultBranch").value("main"));
    }

    @Test
    void shouldReturnNotFoundWhenRepositoryDoesNotExist() throws Exception {
        UUID id = UUID.randomUUID();

        when(getGitRepositoryUseCase.getById(id))
                .thenThrow(
                        new de.tda.repository.domain.exception
                                .GitRepositoryNotFoundException(id)
                );

        mockMvc.perform(get("/api/v1/repositories/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title")
                        .value("Repository not found"))
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void shouldReturnNotFoundWhenRepositoryRevisionDoesNotExist() throws Exception {
        UUID id = UUID.randomUUID();

        when(getGitRepositoryUseCase.getById(id))
                .thenThrow(new GitRepositoryRevisionNotFoundException(id));

        mockMvc.perform(get("/api/v1/repositories/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title")
                        .value("Repository revision not found"))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail")
                        .value("Repository revision not found with ID: " + id));
    }

    @Test
    void shouldGetAllRepositories() throws Exception {
        Instant now = Instant.now();

        GitRepository repository1 = new GitRepository(
                UUID.randomUUID(),
                "https://github.com/example/project-one.git",
                "Project One",
                "main",
                now,
                now
        );

        GitRepository repository2 = new GitRepository(
                UUID.randomUUID(),
                "https://github.com/example/project-two.git",
                "Project Two",
                "develop",
                now,
                now
        );

        when(getAllGitRepositoriesUseCase.getAll())
                .thenReturn(List.of(repository1, repository2));

        mockMvc.perform(get("/api/v1/repositories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].displayName").value("Project One"))
                .andExpect(jsonPath("$[1].displayName").value("Project Two"));
    }
}
