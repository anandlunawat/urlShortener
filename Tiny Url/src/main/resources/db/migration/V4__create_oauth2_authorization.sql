CREATE TABLE oauth2_authorization (
    id VARCHAR(100) NOT NULL,
    registered_client_id VARCHAR(100) NOT NULL,
    principal_name VARCHAR(200) NOT NULL,
    authorization_grant_type VARCHAR(100) NOT NULL,
    authorized_scopes VARCHAR(1000),

    attributes TEXT,
    state VARCHAR(500),

    authorization_code_value TEXT,
    authorization_code_issued_at TIMESTAMP NULL,
    authorization_code_expires_at TIMESTAMP NULL,
    authorization_code_metadata TEXT,

    access_token_value TEXT,
    access_token_issued_at TIMESTAMP NULL,
    access_token_expires_at TIMESTAMP NULL,
    access_token_metadata TEXT,
    access_token_type VARCHAR(100),
    access_token_scopes VARCHAR(1000),

    oidc_id_token_value TEXT,
    oidc_id_token_issued_at TIMESTAMP NULL,
    oidc_id_token_expires_at TIMESTAMP NULL,
    oidc_id_token_metadata TEXT,
    oidc_id_token_claims TEXT,

    refresh_token_value TEXT,
    refresh_token_issued_at TIMESTAMP NULL,
    refresh_token_expires_at TIMESTAMP NULL,
    refresh_token_metadata TEXT,

    user_code_value TEXT,
    user_code_issued_at TIMESTAMP NULL,
    user_code_expires_at TIMESTAMP NULL,
    user_code_metadata TEXT,

    device_code_value TEXT,
    device_code_issued_at TIMESTAMP NULL,
    device_code_expires_at TIMESTAMP NULL,
    device_code_metadata TEXT,

    CONSTRAINT pk_oauth2_authorization
        PRIMARY KEY (id),

    CONSTRAINT fk_oauth2_authorization_registered_client
        FOREIGN KEY (registered_client_id)
        REFERENCES oauth2_registered_client (id)
        ON DELETE RESTRICT
);

CREATE INDEX idx_oauth2_authorization_state
    ON oauth2_authorization (state);

CREATE INDEX idx_oauth2_authorization_code
    ON oauth2_authorization (authorization_code_value(255));

CREATE INDEX idx_oauth2_authorization_principal_client
    ON oauth2_authorization (principal_name, registered_client_id);