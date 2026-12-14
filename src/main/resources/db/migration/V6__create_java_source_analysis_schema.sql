-- V6__create_java_source_analysis_schema.sql
-- Tech Debt Assistant (TDA)
-- Structural Java source analysis results.

CREATE TABLE java_source_analysis (
    id            UUID PRIMARY KEY,
    repository_id UUID        NOT NULL,
    revision_id   UUID        NOT NULL,
    file_id       UUID        NOT NULL,
    package_name  VARCHAR(500),
    imports       JSONB       NOT NULL DEFAULT '[]'::jsonb,
    classes       JSONB       NOT NULL DEFAULT '[]'::jsonb,
    interfaces    JSONB       NOT NULL DEFAULT '[]'::jsonb,
    enums         JSONB       NOT NULL DEFAULT '[]'::jsonb,
    methods       JSONB       NOT NULL DEFAULT '[]'::jsonb,
    created_at    TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_java_source_analysis_revision
        FOREIGN KEY (repository_id, revision_id)
            REFERENCES repository_revision (repository_id, id)
            ON DELETE CASCADE,

    CONSTRAINT fk_java_source_analysis_file
        FOREIGN KEY (revision_id, file_id)
            REFERENCES repository_file (revision_id, id)
            ON DELETE CASCADE,

    CONSTRAINT uq_java_source_analysis_file
        UNIQUE (file_id),

    CONSTRAINT ck_java_source_analysis_package_name
        CHECK (
            package_name IS NULL
                OR length(btrim(package_name)) > 0
            ),

    CONSTRAINT ck_java_source_analysis_imports
        CHECK (jsonb_typeof(imports) = 'array'),

    CONSTRAINT ck_java_source_analysis_classes
        CHECK (jsonb_typeof(classes) = 'array'),

    CONSTRAINT ck_java_source_analysis_interfaces
        CHECK (jsonb_typeof(interfaces) = 'array'),

    CONSTRAINT ck_java_source_analysis_enums
        CHECK (jsonb_typeof(enums) = 'array'),

    CONSTRAINT ck_java_source_analysis_methods
        CHECK (jsonb_typeof(methods) = 'array')
);

COMMENT
ON TABLE java_source_analysis IS
    'Structural Java source analysis results for one immutable repository file snapshot.';

CREATE INDEX ix_java_source_analysis_revision
    ON java_source_analysis (revision_id);

CREATE INDEX ix_java_source_analysis_repository_revision
    ON java_source_analysis (repository_id, revision_id);
