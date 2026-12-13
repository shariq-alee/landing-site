-- The contact form now asks for the details needed to prepare for a discovery
-- call. Rows from before this change only have name, email and message, so the
-- new columns stay nullable; the API requires them for every new submission.
ALTER TABLE contact_submission
    ALTER COLUMN name TYPE VARCHAR(130),
    ADD COLUMN first_name          VARCHAR(60),
    ADD COLUMN last_name           VARCHAR(60),
    ADD COLUMN company             VARCHAR(120),
    ADD COLUMN job_title           VARCHAR(100),
    ADD COLUMN country             VARCHAR(100),
    ADD COLUMN privacy_accepted_at TIMESTAMP(6) WITH TIME ZONE;

-- An optional file sent with a submission (a brief, spec or screenshot).
-- Kept in its own table so listing submissions never loads file contents.
CREATE TABLE contact_attachment (
    id            BIGSERIAL    PRIMARY KEY,
    submission_id BIGINT       NOT NULL UNIQUE
                               REFERENCES contact_submission (id) ON DELETE CASCADE,
    file_name     VARCHAR(255) NOT NULL,
    content_type  VARCHAR(150) NOT NULL,
    size_bytes    BIGINT       NOT NULL,
    data          BYTEA        NOT NULL
);
