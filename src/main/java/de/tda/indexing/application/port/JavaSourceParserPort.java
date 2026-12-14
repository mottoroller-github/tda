package de.tda.indexing.application.port;

import de.tda.indexing.domain.model.JavaSourceAnalysis;

import java.nio.file.Path;

public interface JavaSourceParserPort {

    JavaSourceAnalysis parse(Path sourceFile);
}
