package de.tda.indexing.domain.model;

import java.util.List;

public record JavaSourceAnalysis(
        String packageName,
        List<String> imports,
        List<String> classes,
        List<String> interfaces,
        List<String> enums,
        List<String> methods
) {
    public JavaSourceAnalysis {
        imports = List.copyOf(imports);
        classes = List.copyOf(classes);
        interfaces = List.copyOf(interfaces);
        enums = List.copyOf(enums);
        methods = List.copyOf(methods);
    }
}
