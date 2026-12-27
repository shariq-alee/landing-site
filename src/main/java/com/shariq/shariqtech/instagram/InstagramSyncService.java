package com.shariq.shariqtech.instagram;

import com.shariq.shariqtech.model.GamingPost;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Keeps a cached copy of the Instagram feed for the gaming grid, so the page
 * never calls Instagram on a visit.
 *
 * <p>Nothing here is load-bearing for the page: if the token is missing or a
 * call fails, the cache is simply left as it is and {@link
 * com.shariq.shariqtech.service.GamingService} falls back to the curated
 * tiles in data/gaming.json.
 */
@Service
public class InstagramSyncService {

    private static final Logger log = LoggerFactory.getLogger(InstagramSyncService.class);

    /** Matches a YouTube link anywhere in a caption. */
    private static final Pattern YOUTUBE = Pattern.compile(
            "https?://(?:www\\.)?(?:youtube\\.com/watch\\?v=[\\w-]+|youtu\\.be/[\\w-]+|youtube\\.com/shorts/[\\w-]+)[^\\s]*",
            Pattern.CASE_INSENSITIVE);

    /** Refresh well before the 60-day expiry, and never under 24h old. */
    private static final Duration REFRESH_AFTER = Duration.ofDays(30);

    private final InstagramClient client;
    private final InstagramProperties properties;
    private final InstagramTokenRepository tokens;

    private volatile List<GamingPost.Tile> cached = List.of();
    private volatile Instant lastSync;

    public InstagramSyncService(InstagramClient client, InstagramProperties properties,
                                InstagramTokenRepository tokens) {
        this.client = client;
        this.properties = properties;
        this.tokens = tokens;
    }

    /** Seeds the stored token from configuration the first time only. */
    @PostConstruct
    @Transactional
    public void seedToken() {
        if (!properties.configured() || tokens.existsById(1L)) {
            return;
        }
        tokens.save(new InstagramToken(properties.accessToken(), Instant.now()));
        log.info("INSTAGRAM_SYNC seeded stored token from configuration");
    }

    public List<GamingPost.Tile> tiles() {
        return cached;
    }

    public Instant lastSync() {
        return lastSync;
    }

    /**
     * Pulls the feed. Runs shortly after startup and then on the configured
     * interval; Instagram's CDN URLs carry no documented lifetime, so the
     * images are re-read regularly rather than held for a day.
     */
    @Scheduled(initialDelay = 20_000, fixedDelayString = "#{${instagram.sync-minutes:30} * 60 * 1000}")
    public void sync() {
        String token = currentToken();
        if (token == null) {
            return;
        }

        long started = System.currentTimeMillis();
        try {
            List<InstagramMedia> media = client.media(token);
            cached = media.stream()
                    .filter(m -> m.bestImage() != null)
                    .map(this::toTile)
                    .toList();
            lastSync = Instant.now();
            log.info("INSTAGRAM_SYNC ok posts={} ms={}", cached.size(), System.currentTimeMillis() - started);
        } catch (RuntimeException e) {
            // Keep whatever was cached; the page falls back on its own.
            log.warn("INSTAGRAM_SYNC failed ms={} reason={}",
                    System.currentTimeMillis() - started, e.getClass().getSimpleName());
        }
    }

    /** Rotates the long-lived token and stores the new one. */
    @Scheduled(cron = "${instagram.refresh-cron:0 40 3 * * *}", zone = "UTC")
    @Transactional
    public void refreshToken() {
        InstagramToken stored = tokens.findById(1L).orElse(null);
        if (stored == null || Duration.between(stored.getRefreshedAt(), Instant.now()).compareTo(REFRESH_AFTER) < 0) {
            return;
        }
        try {
            String fresh = client.refresh(stored.getAccessToken());
            if (fresh == null || fresh.isBlank()) {
                log.warn("INSTAGRAM_TOKEN refresh returned no token");
                return;
            }
            stored.update(fresh, Instant.now());
            tokens.save(stored);
            log.info("INSTAGRAM_TOKEN refreshed, valid for a further 60 days");
        } catch (RuntimeException e) {
            log.warn("INSTAGRAM_TOKEN refresh failed reason={}", e.getClass().getSimpleName());
        }
    }

    private String currentToken() {
        if (!properties.configured()) {
            return null;
        }
        return tokens.findById(1L)
                .map(InstagramToken::getAccessToken)
                .orElseGet(properties::accessToken);
    }

    /**
     * Where a tile goes when clicked, best first: an explicit mapping, then a
     * YouTube link in the caption, then the Instagram post itself.
     */
    private GamingPost.Tile toTile(InstagramMedia m) {
        return new GamingPost.Tile(
                m.id(), m.caption(), m.bestImage(), youtubeFor(m), m.permalink(), m.timestamp());
    }

    private String youtubeFor(InstagramMedia m) {
        String mapped = overrides().get(m.id());
        if (mapped != null && !mapped.isBlank()) {
            return mapped;
        }
        if (m.caption() != null) {
            Matcher found = YOUTUBE.matcher(m.caption());
            if (found.find()) {
                return found.group();
            }
        }
        return m.permalink();
    }

    /** Set by GamingService from data/gaming.json; empty until then. */
    private volatile Map<String, String> overrides = Map.of();

    public void overrides(Map<String, String> videoLinks) {
        this.overrides = videoLinks == null ? Map.of() : videoLinks;
    }

    private Map<String, String> overrides() {
        return overrides;
    }
}
