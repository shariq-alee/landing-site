package com.shariq.shariqtech.instagram;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.Duration;
import java.util.List;
import java.util.Map;

/**
 * Talks to "Instagram API with Instagram Login" on graph.instagram.com.
 *
 * <p>The media list is asked for with an explicit field list. Instagram's
 * get-started guide shows the list endpoint returning bare ids, so anything
 * that comes back without a usable image is re-fetched by id rather than
 * dropped.
 */
@Component
public class InstagramClient {

    private static final String MEDIA_FIELDS =
            "id,caption,media_url,media_type,thumbnail_url,permalink,timestamp";

    private final RestClient http;
    private final InstagramProperties properties;

    public InstagramClient(InstagramProperties properties) {
        this.properties = properties;
        this.http = RestClient.builder()
                .baseUrl(properties.apiBase())
                .requestFactory(factory())
                .build();
    }

    private static org.springframework.http.client.ClientHttpRequestFactory factory() {
        var f = new org.springframework.http.client.SimpleClientHttpRequestFactory();
        f.setConnectTimeout((int) Duration.ofSeconds(5).toMillis());
        f.setReadTimeout((int) Duration.ofSeconds(10).toMillis());
        return f;
    }

    /** The account's own posts, newest first as Instagram returns them. */
    public List<InstagramMedia> media(String accessToken) {
        InstagramMedia.Page page = http.get()
                .uri(uri -> uri.path("/{version}/{user}/media")
                        .queryParam("fields", MEDIA_FIELDS)
                        .queryParam("limit", properties.limit())
                        .queryParam("access_token", accessToken)
                        .build(properties.apiVersion(), properties.userId()))
                .retrieve()
                .body(InstagramMedia.Page.class);

        List<InstagramMedia> items = page == null || page.data() == null ? List.of() : page.data();
        return items.stream().map(m -> m.bestImage() != null ? m : detail(m.id(), accessToken)).toList();
    }

    /** One post by id, for when the list came back without fields. */
    private InstagramMedia detail(String id, String accessToken) {
        try {
            InstagramMedia m = http.get()
                    .uri(uri -> uri.path("/{version}/{id}")
                            .queryParam("fields", MEDIA_FIELDS)
                            .queryParam("access_token", accessToken)
                            .build(properties.apiVersion(), id))
                    .retrieve()
                    .body(InstagramMedia.class);
            return m == null ? new InstagramMedia(id, null, null, null, null, null, null) : m;
        } catch (RuntimeException e) {
            return new InstagramMedia(id, null, null, null, null, null, null);
        }
    }

    /**
     * Exchanges the current long-lived token for a fresh 60-day one. Instagram
     * refuses this if the token is under 24 hours old or already expired.
     */
    public String refresh(String accessToken) {
        Map<?, ?> body = http.get()
                .uri(uri -> uri.path("/refresh_access_token")
                        .queryParam("grant_type", "ig_refresh_token")
                        .queryParam("access_token", accessToken)
                        .build())
                .retrieve()
                .body(Map.class);

        Object token = body == null ? null : body.get("access_token");
        return token == null ? null : token.toString();
    }
}
