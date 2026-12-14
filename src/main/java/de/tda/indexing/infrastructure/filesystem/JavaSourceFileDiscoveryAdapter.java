package de.tda.indexing.infrastructure.filesystem;

import de.tda.indexing.application.port.SourceFileDiscoveryPort;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.LinkOption;
import java.util.List;
import java.util.stream.Stream;

@Component
public class JavaSourceFileDiscoveryAdapter
        implements SourceFileDiscoveryPort {

    @Override
    public List<Path> discoverJavaFiles(Path repositoryDirectory) {

        if (repositoryDirectory == null) {
            throw new IllegalArgumentException(
                    "Repository directory must not be null");
        }

        Path root = repositoryDirectory.toAbsolutePath().normalize();

        if (!Files.isDirectory(root, LinkOption.NOFOLLOW_LINKS)) {
            throw new IllegalArgumentException(
                    "Repository directory must be a valid directory");
        }

        try (Stream<Path> paths = Files.walk(root)) {

            return paths
                    .filter(path -> !path.equals(root))
                    .filter(path -> !path.startsWith(root.resolve(".git")))
                    .filter(path -> Files.isRegularFile(
                            path,
                            LinkOption.NOFOLLOW_LINKS
                    ))
                    .filter(path -> path.toString().endsWith(".java"))
                    .map(root::relativize)
                    .sorted()
                    .toList();

        } catch (IOException e) {
            throw new IllegalStateException(
                    "Failed to discover Java source files", e);
        }
    }
}
