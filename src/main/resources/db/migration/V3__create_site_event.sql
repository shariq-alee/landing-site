-- One row per page view, link click or page exit on the site, sent by /js/track.js to
-- POST /api/track. It is first-party analytics: nothing goes to a third party.
--
-- The visitor's IP address is never stored as-is. ip_hash is an HMAC of the
-- address with a server-side secret, so repeat visits from one address can be
-- grouped without the address itself being recoverable; ip_prefix keeps only
-- the network part (IPv4 /24, IPv6 /48), which is enough for rough location
-- and spotting abuse. Browsers that send Do Not Track or Global Privacy
-- Control are not tracked at all, and known bots are skipped.
CREATE TABLE site_event (
    id            BIGSERIAL    PRIMARY KEY,
    occurred_at   TIMESTAMP(6) WITH TIME ZONE NOT NULL DEFAULT now(),
    event_type    VARCHAR(16)  NOT NULL CHECK (event_type IN ('pageview', 'click', 'leave')),

    -- What was seen or clicked
    path          VARCHAR(500) NOT NULL,
    page_title    VARCHAR(300),
    link_url      VARCHAR(1000),
    link_text     VARCHAR(200),
    link_kind     VARCHAR(16),            -- internal, external, email, phone, download

    -- Engagement, sent once when the visitor leaves a page ('leave' events)
    engaged_ms    INTEGER,                -- time the page was visible, in milliseconds
    scroll_pct    SMALLINT,               -- deepest scroll reached, 0-100

    -- Where the visitor came from
    referrer      VARCHAR(1000),
    referrer_host VARCHAR(255),
    utm_source    VARCHAR(200),
    utm_medium    VARCHAR(200),
    utm_campaign  VARCHAR(200),
    utm_term      VARCHAR(200),
    utm_content   VARCHAR(200),

    -- Who, pseudonymously: random IDs created in the browser
    visitor_id    UUID,                   -- kept in localStorage, survives return visits
    session_id    UUID,                   -- kept in sessionStorage, one per tab session
    is_new_visitor BOOLEAN,

    -- Network and rough location
    ip_hash       CHAR(64),
    ip_prefix     VARCHAR(64),
    country       VARCHAR(2),             -- from Cloudflare's CF-IPCountry header
    region        VARCHAR(100),           -- only if Cloudflare location headers are on
    city          VARCHAR(100),

    -- Device and browser
    user_agent    VARCHAR(500),
    browser       VARCHAR(40),
    os            VARCHAR(40),
    device_type   VARCHAR(16),            -- mobile, tablet, desktop
    language      VARCHAR(35),
    timezone      VARCHAR(64),
    screen_width  INTEGER,
    screen_height INTEGER,
    viewport_width  INTEGER,
    viewport_height INTEGER
);

CREATE INDEX site_event_occurred_at_idx ON site_event (occurred_at);
CREATE INDEX site_event_path_idx        ON site_event (path, occurred_at);
CREATE INDEX site_event_visitor_idx     ON site_event (visitor_id, occurred_at);
