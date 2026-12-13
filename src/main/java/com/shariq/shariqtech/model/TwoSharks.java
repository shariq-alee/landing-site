package com.shariq.shariqtech.model;

import java.util.List;

/**
 * Marketing, support and privacy content for the 2 Sharks game, loaded from
 * data/two-sharks.json. The numbers (points, pearls, shark prices, zones and
 * daily gifts) come straight from the game's source, so keep them in step
 * when the game changes. Shared shapes reuse the Glimmora records.
 */
public record TwoSharks(
        String name,
        String fullName,
        String tagline,
        String promo,
        String intro,
        List<String> description,
        Glimmora.Availability availability,
        List<Glimmora.Feature> features,
        List<Glimmora.ScoreRule> scoring,
        List<Glimmora.Screenshot> screenshots,
        List<Shark> sharks,
        List<Biome> biomes,
        List<Integer> dailyGifts,
        List<String> languages,
        Glimmora.Support support,
        Glimmora.Privacy privacy
) {

    /** A shark skin in the wardrobe; price is in pearls, 0 means unlocked from the start. */
    public record Shark(String name, int price, String look) {}

    /** An ocean zone, reached once a single dive's score passes {@code score}. */
    public record Biome(String name, int score) {}
}
