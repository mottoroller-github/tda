package de.tda.repository.application.port;

import java.nio.file.Path;

public interface GitOperationsPort {

    Path cloneRepository(String cloneUrl, Path targetDirectory);

    String resolveHeadCommit(Path repositoryDirectory);

    String resolveHeadBranch(Path repositoryDirectory);

    boolean isRepository(Path repositoryDirectory);
}
