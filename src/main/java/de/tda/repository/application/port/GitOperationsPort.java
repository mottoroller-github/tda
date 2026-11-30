package de.tda.repository.application.port;

import java.nio.file.Path;

public interface GitOperationsPort {

    Path cloneRepository(String cloneUrl, Path targetDirectory);

}
