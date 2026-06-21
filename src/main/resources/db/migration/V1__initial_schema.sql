CREATE TABLE tenants (
                         id UUID PRIMARY KEY,
                         name VARCHAR(255) NOT NULL,
                         api_key VARCHAR(512) UNIQUE NOT NULL,
                         plan VARCHAR(50) NOT NULL,
                         es_index_prefix VARCHAR(100) NOT NULL,
                         created_at TIMESTAMP NOT NULL
);

CREATE TABLE users (
                       id UUID PRIMARY KEY,
                       tenant_id UUID NOT NULL REFERENCES tenants(id),
                       email VARCHAR(255) UNIQUE NOT NULL,
                       password_hash VARCHAR(255) NOT NULL,
                       role VARCHAR(50) NOT NULL,
                       created_at TIMESTAMP NOT NULL
);

CREATE TABLE documents (
                           id UUID PRIMARY KEY,
                           tenant_id UUID NOT NULL REFERENCES tenants(id),
                           original_filename VARCHAR(500),
                           content_type VARCHAR(100),
                           file_size_bytes BIGINT,
                           status VARCHAR(50),
                           created_at TIMESTAMP,
                           indexed_at TIMESTAMP
);

CREATE TABLE document_chunks (
                                 id UUID PRIMARY KEY,
                                 document_id UUID NOT NULL REFERENCES documents(id),
                                 tenant_id UUID NOT NULL REFERENCES tenants(id),
                                 chunk_index INT,
                                 text TEXT,
                                 token_count INT,
                                 page_number INT,
                                 created_at TIMESTAMP
);

CREATE TABLE ingestion_jobs (
                                id UUID PRIMARY KEY,
                                document_id UUID NOT NULL REFERENCES documents(id),
                                tenant_id UUID NOT NULL REFERENCES tenants(id),
                                status VARCHAR(50),
                                started_at TIMESTAMP,
                                completed_at TIMESTAMP,
                                error_message TEXT
);
