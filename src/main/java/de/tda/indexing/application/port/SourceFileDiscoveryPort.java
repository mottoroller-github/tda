package de.tda.indexing.application.port;

import java.nio.file.Path;
import java.util.List;

public interface SourceFileDiscoveryPort {

    List<Path> discoverJavaFiles(Path repositoryDirectory);
}
