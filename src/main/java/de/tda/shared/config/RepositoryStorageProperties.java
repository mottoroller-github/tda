package de.tda.shared.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.nio.file.Path;

@Component
@ConfigurationProperties(prefix = "tda.storage")
public class RepositoryStorageProperties {

    private Path repositoryDirectory;

    public Path getRepositoryDirectory() {
        return repositoryDirectory;
    }

    public void setRepositoryDirectory(Path repositoryDirectory) {
        this.repositoryDirectory = repositoryDirectory;
    }
}
