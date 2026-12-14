ALTER TABLE documents
    ADD COLUMN description TEXT,
    ADD COLUMN status VARCHAR(32) NOT NULL DEFAULT 'DRAFT';

CREATE INDEX idx_documents_created_at ON documents (created_at DESC);