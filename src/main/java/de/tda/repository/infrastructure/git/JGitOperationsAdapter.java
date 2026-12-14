package de.tda.repository.infrastructure.git;

import de.tda.repository.application.port.GitOperationsPort;
import de.tda.repository.domain.valueobject.CommitHash;
import org.eclipse.jgit.api.Git;
import org.eclipse.jgit.api.errors.GitAPIException;
import org.eclipse.jgit.lib.Repository;
import org.eclipse.jgit.storage.file.FileRepositoryBuilder;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@Component
public class JGitOperationsAdapter implements GitOperationsPort {

    @Override
    public Path cloneRepository(String cloneUrl, Path targetDirectory) {

        validateCloneUrl(cloneUrl);
        validateTargetDirectory(targetDirectory);

        try (Git git = Git.cloneRepository()
                .setURI(cloneUrl)
                .setDirectory(targetDirectory.toFile())
                .call()) {

            return targetDirectory.toAbsolutePath().normalize();

        } catch (GitAPIException e) {
            throw new IllegalStateException(
                    "Failed to clone Git repository: " + cloneUrl,
                    e
            );
        }
    }

    @Override
    public String resolveHeadCommit(Path repositoryDirectory) {
        if (repositoryDirectory == null) {
            throw new IllegalArgumentException(
                    "Repository directory must not be null");
        }

        try (Git git = Git.open(repositoryDirectory.toFile())) {
            return git.getRepository()
                    .resolve("HEAD")
                    .getName();
        } catch (IOException e) {
            throw new IllegalStateException(
                    "Failed to resolve repository HEAD", e);
        }
    }

    @Override
    public String resolveHeadBranch(Path repositoryDirectory) {
        if (repositoryDirectory == null) {
            throw new IllegalArgumentException(
                    "Repository directory must not be null");
        }

        try (Git git = Git.open(repositoryDirectory.toFile())) {
            return git.getRepository().getBranch();
        } catch (IOException e) {
            throw new IllegalStateException(
                    "Failed to resolve repository branch", e);
        }
    }

    @Override
    public boolean isRepository(Path repositoryDirectory) {
        if (repositoryDirectory == null || !Files.isDirectory(repositoryDirectory)) {
            return false;
        }

        try (Repository repository = new FileRepositoryBuilder()
                .setGitDir(repositoryDirectory.resolve(".git").toFile())
                .readEnvironment()
                .findGitDir()
                .build()) {

            return repository.getObjectDatabase().exists();

        } catch (IOException exception) {
            return false;
        }
    }

    private void validateCloneUrl(String cloneUrl) {
        if (cloneUrl == null || cloneUrl.isBlank()) {
            throw new IllegalArgumentException(
                    "Clone URL must not be blank"
            );
        }

        if (!cloneUrl.startsWith("https://")) {
            throw new IllegalArgumentException(
                    "Only HTTPS clone URLs are allowed"
            );
        }
    }

    private void validateTargetDirectory(Path targetDirectory) {
        if (targetDirectory == null) {
            throw new IllegalArgumentException(
                    "Target directory must not be null"
            );
        }

        if (Files.exists(targetDirectory)) {
            throw new IllegalArgumentException(
                    "Target directory must not already exist"
            );
        }
    }
}
