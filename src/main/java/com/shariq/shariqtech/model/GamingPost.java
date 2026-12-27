package com.shariq.shariqtech.model;

import java.util.List;

/**
 * The gaming page: a grid that mirrors the Instagram feed, where each tile
 * opens the YouTube video for that post. Backed by data/gaming.json, so
 * adding a post is a data edit rather than a code change.
 */
public record GamingPost(
        String title,
        String intro,
        String instagramUrl,
        String youtubeUrl,
        List<Tile> posts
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
