CREATE TABLE refresh_tokens (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL REFERENCES app_users(id) ON DELETE CASCADE,
    token_hash VARCHAR(64) NOT NULL UNIQUE,
    expires_at TIMESTAMPTZ NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    revoked_at TIMESTAMPTZ NULL,
    replaced_by UUID NULL REFERENCES refresh_tokens(id),
    CONSTRAINT ck_refresh_token_expiry CHECK (expires_at > created_at)
);
CREATE INDEX ix_refresh_tokens_user ON refresh_tokens(user_id);
CREATE INDEX ix_refresh_tokens_expiry ON refresh_tokens(expires_at);

CREATE TABLE sharia_project_reviews (
    id UUID PRIMARY KEY,
    project_id UUID NOT NULL REFERENCES projects(id),
    reviewer_id UUID NOT NULL REFERENCES app_users(id),
    decision VARCHAR(20) NOT NULL CHECK (decision IN ('APPROVED','REJECTED')),
    rationale TEXT NOT NULL,
    standard_reference VARCHAR(120) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX ix_sharia_reviews_project_created ON sharia_project_reviews(project_id, created_at DESC);

-- Review decisions are append-only through the application and database trigger.
CREATE FUNCTION prevent_sharia_review_mutation() RETURNS trigger AS $$
BEGIN
    RAISE EXCEPTION 'Sharia review history is immutable';
END;
$$ LANGUAGE plpgsql;
CREATE TRIGGER trg_sharia_review_immutable
BEFORE UPDATE OR DELETE ON sharia_project_reviews
FOR EACH ROW EXECUTE FUNCTION prevent_sharia_review_mutation();
