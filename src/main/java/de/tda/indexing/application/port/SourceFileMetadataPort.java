package de.tda.indexing.application.port;

import java.nio.file.Path;

public interface SourceFileMetadataPort {

    String calculateSha256(Path repositoryDirectory, Path relativeFilePath);

    long getFileSize(Path repositoryDirectory, Path relativeFilePath);
}
