package de.tda.indexing.infrastructure.parser;

import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.ClassOrInterfaceDeclaration;
import com.github.javaparser.ast.body.EnumDeclaration;
import com.github.javaparser.ast.body.MethodDeclaration;
import de.tda.indexing.application.port.JavaSourceParserPort;
import de.tda.indexing.domain.model.JavaSourceAnalysis;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

@Component
public class JavaParserAdapter implements JavaSourceParserPort {

    @Override
    public JavaSourceAnalysis parse(Path sourceFile) {
        if (sourceFile == null) {
            throw new IllegalArgumentException(
                    "Source file must not be null"
            );
        }

        if (!sourceFile.toString().endsWith(".java")) {
            throw new IllegalArgumentException(
                    "Source file must have a .java extension"
            );
        }

        try {
            CompilationUnit compilationUnit =
                    StaticJavaParser.parse(sourceFile);

            String packageName = compilationUnit.getPackageDeclaration()
                    .map(packageDeclaration ->
                            packageDeclaration.getNameAsString())
                    .orElse(null);

            List<String> imports = compilationUnit.getImports()
                    .stream()
                    .map(importDeclaration ->
                            importDeclaration.getNameAsString())
                    .toList();

            List<String> classes = compilationUnit
                    .findAll(ClassOrInterfaceDeclaration.class)
                    .stream()
                    .filter(declaration -> !declaration.isInterface())
                    .map(ClassOrInterfaceDeclaration::getNameAsString)
                    .toList();

            List<String> interfaces = compilationUnit
                    .findAll(ClassOrInterfaceDeclaration.class)
                    .stream()
                    .filter(ClassOrInterfaceDeclaration::isInterface)
                    .map(ClassOrInterfaceDeclaration::getNameAsString)
                    .toList();

            List<String> enums = compilationUnit
                    .findAll(EnumDeclaration.class)
                    .stream()
                    .map(EnumDeclaration::getNameAsString)
                    .toList();

            List<String> methods = compilationUnit
                    .findAll(MethodDeclaration.class)
                    .stream()
                    .map(MethodDeclaration::getNameAsString)
                    .toList();

            return new JavaSourceAnalysis(
                    packageName,
                    imports,
                    classes,
                    interfaces,
                    enums,
                    methods
            );

        } catch (IOException exception) {
            throw new IllegalStateException(
                    "Failed to read Java source file",
                    exception
            );
        }
    }
}
