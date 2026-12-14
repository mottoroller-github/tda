package de.tda.repository.infrastructure.git;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

class JGitOperationsAdapterIntegrationTest {

    private final JGitOperationsAdapter adapter =
            new JGitOperationsAdapter();

    @TempDir
    Path tempDirectory;

    @Test
    void shouldClonePublicGitRepository() throws Exception {

        String cloneUrl =
                "https://github.com/mottoroller-github/tda-test-repository.git";

        Path targetDirectory =
                tempDirectory.resolve("cloned-repository");

        Path clonedRepository =
                adapter.cloneRepository(cloneUrl, targetDirectory);

        assertThat(clonedRepository)
                .exists()
                .isDirectory();

        assertThat(clonedRepository.resolve(".git"))
                .exists();

        assertThat(clonedRepository.resolve("README.md"))
                .exists()
                .isRegularFile();

        String readmeContent = Files.readString(
                clonedRepository.resolve("README.md")
        );

        assertThat(readmeContent)
                .isNotBlank();
    }

    @Test
    void shouldResolveHeadCommitAfterClone() {
        Path targetDirectory = tempDirectory.resolve("repository");

        adapter.cloneRepository(
                "https://github.com/mottoroller-github/tda-test-repository",
                targetDirectory
        );

        String commitHash = adapter.resolveHeadCommit(
                targetDirectory
        );

        assertThat(commitHash)
                .isNotBlank()
                .hasSize(40);
    }
}
