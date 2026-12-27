package com.shariq.shariqtech.instagram;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/**
 * The slice of Instagram's IG Media object this site uses.
 *
 * <p>{@code mediaUrl} is optional by design: Instagram omits it for videos
 * whose audio is copyrighted, and the docs say to fall back to
 * {@code thumbnailUrl} or {@code permalink}. {@code caption} is documented
 * only for the Facebook Login setup, so it may be absent here too - nothing
 * depends on it being present.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record InstagramMedia(
        String id,
        String caption,
        @JsonProperty("media_url") String mediaUrl,
        @JsonProperty("media_type") String mediaType,
        @JsonProperty("thumbnail_url") String thumbnailUrl,
        String permalink,
        String timestamp
) {

    /** VIDEO media carries a poster frame; images do not. */
    public String bestImage() {
        if (thumbnailUrl != null && !thumbnailUrl.isBlank()) return thumbnailUrl;
        return mediaUrl;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Page(List<InstagramMedia> data) {}
}
