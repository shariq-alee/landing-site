package com.shariq.shariqtech.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shariq.shariqtech.model.GamingPost;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.Comparator;
import java.util.List;

/**
 * Loads the gaming grid once at startup. Editing data/gaming.json is enough
 * to add, remove or reorder tiles - no code change needed.
 *
 * <p>Tiles are served newest first. A tile without a postedAt still appears,
 * sorted after the dated ones, so a half-filled entry is never dropped
 * silently.
 */
@Service
public class GamingService {

    private final GamingPost content;

    public GamingService() throws IOException {
        GamingPost loaded = new ObjectMapper()
                .readValue(new ClassPathResource("data/gaming.json").getInputStream(), GamingPost.class);

        List<GamingPost.Tile> ordered = loaded.posts().stream()
                .sorted(Comparator.comparing(
                        GamingPost.Tile::postedAt,
                        Comparator.nullsLast(Comparator.reverseOrder())))
                .toList();

        this.content = new GamingPost(loaded.title(), loaded.intro(), loaded.instagramUrl(),
                loaded.youtubeUrl(), ordered);
    }

    public GamingPost content() {
        return content;
    }
}
