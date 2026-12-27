package com.shariq.shariqtech.model;

import java.util.List;
import java.util.Map;

/**
 * The gaming page: a grid that mirrors the Instagram feed, where each tile
 * opens the YouTube video for that post. Backed by data/gaming.json, so
 * adding a post is a data edit rather than a code change.
 *
 * <p>When the Instagram sync is switched on it supplies the tiles instead, and
 * {@code videoLinks} maps an Instagram media id to the YouTube link for that
 * post - needed because Instagram documents {@code caption} only for the
 * Facebook Login setup, so captions may not arrive at all.
 */
public record GamingPost(
        String title,
        String intro,
        String instagramUrl,
        String youtubeUrl,
        List<Tile> posts,
        Map<String, String> videoLinks
) {

    /**
     * One square in the grid. {@code image} is the thumbnail, {@code videoUrl}
     * is where clicking it goes, and {@code permalink} is the original
     * Instagram post, shown as a secondary link.
     */
    public record Tile(
            String id,
            String caption,
            String image,
            String videoUrl,
            String permalink,
            String postedAt
    ) {}
}
