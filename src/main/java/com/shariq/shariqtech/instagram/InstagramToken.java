package com.shariq.shariqtech.instagram;

import jakarta.persistence.*;

import java.time.Instant;

/**
 * The current long-lived Instagram token. It lives in the database because a
 * refresh returns a NEW token: keeping it only in memory or in an environment
 * variable means every redeploy reverts to the original, which then expires
 * 60 days after it was issued and cannot be refreshed again.
 *
 * <p>Single row, id = 1.
 */
@Entity
@Table(name = "instagram_token")
public class InstagramToken {

    @Id
    private Long id = 1L;

    @Column(name = "access_token", nullable = false, length = 512)
    private String accessToken;

    @Column(name = "refreshed_at", nullable = false)
    private Instant refreshedAt;

    protected InstagramToken() {}

    public InstagramToken(String accessToken, Instant refreshedAt) {
        this.id = 1L;
        this.accessToken = accessToken;
        this.refreshedAt = refreshedAt;
    }

    public String getAccessToken() { return accessToken; }
    public Instant getRefreshedAt() { return refreshedAt; }

    public void update(String accessToken, Instant refreshedAt) {
        this.accessToken = accessToken;
        this.refreshedAt = refreshedAt;
    }
}
