-- Holds the current long-lived Instagram access token. Refreshing returns a
-- new token, so it has to survive a redeploy: an environment variable would
-- revert on every restart and the original would eventually expire for good.
-- One row, id = 1.
CREATE TABLE instagram_token (
    id           BIGINT       PRIMARY KEY,
    access_token VARCHAR(512) NOT NULL,
    refreshed_at TIMESTAMP(6) WITH TIME ZONE NOT NULL
);
