-- V8__create_llm_execution.sql
-- Tech Debt Assistant (TDA)

CREATE TABLE llm_execution
(
    id                  UUID PRIMARY KEY,
    review_session_id   UUID         NOT NULL,

    provider            VARCHAR(100) NOT NULL,
    model_name          VARCHAR(150) NOT NULL,
    model_version       VARCHAR(150),
    prompt_version      VARCHAR(100),

    system_prompt       TEXT,
    user_prompt         TEXT,
    response            TEXT,

    input_tokens        INTEGER,
    output_tokens       INTEGER,
    cached_input_tokens INTEGER,

    estimated_cost      NUMERIC(15, 8),
    duration_millis     BIGINT,

    status              VARCHAR(20)  NOT NULL,

    error_code          VARCHAR(100),
    error_message       TEXT,

    finish_reason       VARCHAR(100),
    request_id          VARCHAR(255),

    started_at          TIMESTAMPTZ  NOT NULL,
    completed_at        TIMESTAMPTZ,

    CONSTRAINT fk_llm_execution_review_session FOREIGN KEY (review_session_id) REFERENCES review_session (id) ON DELETE CASCADE,

    CONSTRAINT ck_llm_execution_provider CHECK (length(btrim(provider)) > 0),

    CONSTRAINT ck_llm_execution_model_name CHECK (length(btrim(model_name)) > 0),

    CONSTRAINT ck_llm_execution_status CHECK (status IN ('RUNNING', 'COMPLETED', 'FAILED')),

    CONSTRAINT ck_llm_execution_tokens CHECK ( (input_tokens IS NULL OR input_tokens >= 0) AND
                                               (output_tokens IS NULL OR output_tokens >= 0) AND
                                               (cached_input_tokens IS NULL OR cached_input_tokens >= 0) ),

    CONSTRAINT ck_llm_execution_cost CHECK (estimated_cost IS NULL OR estimated_cost >= 0),

    CONSTRAINT ck_llm_execution_duration CHECK (duration_millis IS NULL OR duration_millis >= 0),

    CONSTRAINT ck_llm_execution_timestamps CHECK ( completed_at IS NULL OR completed_at >= started_at ),

    CONSTRAINT ck_llm_execution_completed CHECK ( status NOT IN ('COMPLETED', 'FAILED') OR completed_at IS NOT NULL )
);

CREATE INDEX ix_llm_execution_review_session ON llm_execution (review_session_id);

CREATE INDEX ix_llm_execution_status ON llm_execution (status);

CREATE INDEX ix_llm_execution_started_at ON llm_execution (started_at);

COMMENT
ON TABLE llm_execution IS
    'Records individual LLM executions and their telemetry.';
