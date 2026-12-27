package com.shariq.shariqtech.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shariq.shariqtech.instagram.InstagramSyncService;
import com.shariq.shariqtech.model.GamingPost;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/**
 * Serves the gaming grid. Tiles come from the Instagram sync when it has
 * pulled anything, and from data/gaming.json otherwise - so the page works
 * before the sync is configured, and keeps working if a pull fails.
 */
@Service
public class GamingService {

    private final GamingPost curated;
    private final InstagramSyncService instagram;

    public GamingService(InstagramSyncService instagram) throws IOException {
        this.instagram = instagram;

        GamingPost loaded = new ObjectMapper()
                .readValue(new ClassPathResource("data/gaming.json").getInputStream(), GamingPost.class);

        List<GamingPost.Tile> ordered = loaded.posts() == null ? List.of() : loaded.posts().stream()
                .sorted(Comparator.comparing(
                        GamingPost.Tile::postedAt,
                        Comparator.nullsLast(Comparator.reverseOrder())))
                .toList();

        Map<String, String> links = loaded.videoLinks() == null ? Map.of() : loaded.videoLinks();
        this.curated = new GamingPost(loaded.title(), loaded.intro(), loaded.instagramUrl(),
                loaded.youtubeUrl(), ordered, links);

        instagram.overrides(links);
    }

    public GamingPost content() {
        List<GamingPost.Tile> synced = instagram.tiles();
        List<GamingPost.Tile> tiles = synced.isEmpty() ? curated.posts() : synced;

        return new GamingPost(curated.title(), curated.intro(), curated.instagramUrl(),
                curated.youtubeUrl(), tiles, curated.videoLinks());
    }
}
