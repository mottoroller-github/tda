ALTER TABLE review_finding
    ADD COLUMN analyzer VARCHAR(50);

ALTER TABLE review_finding
    ADD CONSTRAINT ck_review_finding_analyzer CHECK ( analyzer IS NULL OR analyzer IN
                                                                          ('SONARQUBE', 'SPOTBUGS', 'DEPENDENCY_CHECK',
                                                                           'TDA') );

COMMENT
ON COLUMN review_finding.analyzer IS
    'Specific tool that produced the finding.';
