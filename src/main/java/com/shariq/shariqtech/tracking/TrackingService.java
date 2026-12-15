package com.shariq.shariqtech.tracking;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.net.InetAddress;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.HexFormat;
import java.util.Locale;
import java.util.UUID;

/**
 * Stores page views and link clicks in the site_event table.
 *
 * <p>IP addresses are pseudonymised before they reach the database: an HMAC
 * with TRACKING_SECRET groups repeat visits from one address, and a truncated
 * prefix keeps the network for rough location. Without TRACKING_SECRET a random
 * key is used, which still hides the address but changes on every restart.
 */
@Service
public class TrackingService {

    private static final Logger log = LoggerFactory.getLogger(TrackingService.class);

    private final JdbcTemplate jdbc;
    private final byte[] secret;
    private final int retentionDays;

    public TrackingService(JdbcTemplate jdbc,
                           @Value("${tracking.secret:}") String secret,
                           @Value("${tracking.retention-days:395}") int retentionDays) {
        this.jdbc = jdbc;
        this.retentionDays = retentionDays;
        if (secret == null || secret.isBlank()) {
            byte[] random = new byte[32];
            new SecureRandom().nextBytes(random);
            this.secret = random;
            log.warn("TRACKING_SECRET is not set; IP hashes will not match across restarts");
        } else {
            this.secret = secret.getBytes(StandardCharsets.UTF_8);
        }
    }

    /** Where the visitor is, as far as the request headers tell us. */
    public record Origin(String ip, String country, String region, String city, String userAgent) {}

    /** Returns false when the event was skipped (for example, a bot). */
    public boolean record(TrackRequest r, Origin origin) {
        UserAgentInfo ua = UserAgentInfo.parse(origin.userAgent());
        if (ua.bot()) return false;

        String referrer = clean(r.referrer());
        String referrerHost = host(referrer);
        // Navigation inside the site is not a referral.
        if (referrerHost != null && referrerHost.endsWith("shariq.tech")) {
            referrer = null;
            referrerHost = null;
        }

        jdbc.update("""
                INSERT INTO site_event (
                    event_type, path, page_title, link_url, link_text, link_kind, engaged_ms, scroll_pct,
                    referrer, referrer_host, utm_source, utm_medium, utm_campaign, utm_term, utm_content,
                    visitor_id, session_id, is_new_visitor,
                    ip_hash, ip_prefix, country, region, city,
                    user_agent, browser, os, device_type, language, timezone,
                    screen_width, screen_height, viewport_width, viewport_height)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """,
                r.type(), r.path(), clean(r.title()), clean(r.linkUrl()), clean(r.linkText()), linkKind(r.linkUrl()), r.engagedMs(), r.scrollPct(),
                referrer, referrerHost,
                clean(r.utmSource()), clean(r.utmMedium()), clean(r.utmCampaign()), clean(r.utmTerm()), clean(r.utmContent()),
                uuid(r.visitorId()), uuid(r.sessionId()), r.newVisitor(),
                hashIp(origin.ip()), prefix(origin.ip()), country(origin.country()),
                limit(origin.region(), 100), limit(origin.city(), 100),
                limit(origin.userAgent(), 500), ua.browser(), ua.os(), ua.deviceType(),
                clean(r.language()), clean(r.timezone()),
                r.screenWidth(), r.screenHeight(), r.viewportWidth(), r.viewportHeight());
        return true;
    }

    /** Deletes events older than the retention period, once a day at 03:17 UTC. */
    @Scheduled(cron = "0 17 3 * * *", zone = "UTC")
    public void purgeOldEvents() {
        int removed = jdbc.update(
                "DELETE FROM site_event WHERE occurred_at < now() - make_interval(days => ?)", retentionDays);
        if (removed > 0) log.info("Removed {} site events older than {} days", removed, retentionDays);
    }

    // ---- helpers ----

    String hashIp(String ip) {
        if (ip == null || ip.isBlank()) return null;
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret, "HmacSHA256"));
            return HexFormat.of().formatHex(mac.doFinal(ip.getBytes(StandardCharsets.UTF_8)));
        } catch (GeneralSecurityException e) {
            return null;
        }
    }

    /** IPv4 keeps the first three octets (a /24), IPv6 the first three groups (a /48). */
    static String prefix(String ip) {
        if (ip == null || ip.isBlank()) return null;
        // Only IP literals: getByName on anything else would trigger a DNS lookup.
        if (!ip.matches("[0-9a-fA-F:.]+")) return null;
        try {
            byte[] b = InetAddress.getByName(ip).getAddress();
            if (b.length == 4) {
                return (b[0] & 0xff) + "." + (b[1] & 0xff) + "." + (b[2] & 0xff) + ".0/24";
            }
            byte[] head = Arrays.copyOf(b, 16);
            Arrays.fill(head, 6, 16, (byte) 0);
            return InetAddress.getByAddress(head).getHostAddress() + "/48";
        } catch (Exception e) {
            return null;
        }
    }

    private static String linkKind(String url) {
        if (url == null || url.isBlank()) return null;
        String u = url.toLowerCase(Locale.ROOT);
        if (u.startsWith("mailto:")) return "email";
        if (u.startsWith("tel:")) return "phone";
        if (u.matches(".*\\.(pdf|zip|docx?|xlsx?|pptx?)(\\?.*)?$")) return "download";
        String h = host(url);
        return h == null || h.endsWith("shariq.tech") ? "internal" : "external";
    }

    private static String host(String url) {
        if (url == null) return null;
        try {
            String h = URI.create(url).getHost();
            return h == null ? null : limit(h.toLowerCase(Locale.ROOT), 255);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private static String country(String code) {
        if (code == null) return null;
        String c = code.trim().toUpperCase(Locale.ROOT);
        return c.matches("[A-Z]{2}") && !c.equals("XX") && !c.equals("T1") ? c : null;
    }

    private static UUID uuid(String s) {
        return s == null ? null : UUID.fromString(s);
    }

    /** Strips control characters and blanks; the request is already length-checked. */
    private static String clean(String s) {
        if (s == null) return null;
        String t = s.replaceAll("\\p{Cntrl}", " ").strip();
        return t.isEmpty() ? null : t;
    }

    private static String limit(String s, int max) {
        String t = clean(s);
        return t == null || t.length() <= max ? t : t.substring(0, max);
    }
}
