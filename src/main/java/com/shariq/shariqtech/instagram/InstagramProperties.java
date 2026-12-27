package com.shariq.shariqtech.instagram;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Settings for the Instagram sync. This uses "Instagram API with Instagram
 * Login" on graph.instagram.com, which - unlike the Facebook Login setup -
 * needs no Facebook Page behind the professional account.
 *
 * <p>The sync stays off until an access token is configured, so the site runs
 * unchanged without one.
 *
 * @param accessToken   long-lived token; seeds the stored token on first run
 * @param userId        "me" works for the account the token belongs to
 * @param apiBase       overridable so tests can point at a local stub
 * @param limit         how many posts to pull
 * @param syncMinutes   how often to re-pull; Instagram CDN URLs can expire,
 *                      so this is deliberately short rather than daily
 */
@ConfigurationProperties("instagram")
public record InstagramProperties(
        String accessToken,
        String userId,
        String apiBase,
        String apiVersion,
        Integer limit,
        Integer syncMinutes
) {

    public InstagramProperties {
        userId = (userId == null || userId.isBlank()) ? "me" : userId;
        apiBase = (apiBase == null || apiBase.isBlank()) ? "https://graph.instagram.com" : apiBase;
        apiVersion = (apiVersion == null || apiVersion.isBlank()) ? "v27.0" : apiVersion;
        limit = (limit == null || limit <= 0) ? 24 : limit;
        syncMinutes = (syncMinutes == null || syncMinutes <= 0) ? 30 : syncMinutes;
    }

    public boolean configured() {
        return accessToken != null && !accessToken.isBlank();
    }
}
