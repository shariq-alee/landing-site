package com.shariq.shariqtech.model;

import java.util.List;

/**
 * Marketing, support and privacy content for the Glimmora game, loaded from
 * data/glimmora.json. The copy mirrors the game's own App Store listing and
 * privacy policy, so the two cannot drift apart silently.
 */
public record Glimmora(
        String name,
        String fullName,
        String tagline,
        String promo,
        String intro,
        List<String> description,
        Availability availability,
        List<Feature> features,
        List<ScoreRule> scoring,
        List<Screenshot> screenshots,
        Support support,
        Privacy privacy
) {

    public record Availability(
            String platforms,
            String requires,
            String price,
            String ageRating,
            String category,
            String appStoreUrl,
            String status
    ) {}

    public record Feature(String icon, String title, String body) {}

    public record ScoreRule(String event, String points) {}

    public record Screenshot(String src, String alt, String caption) {}

    public record Support(String intro, String contactUrl, String contactLabel, List<Faq> faq) {}

    public record Faq(String question, String answer) {}

    public record Privacy(String lastUpdated, String summary, List<Section> sections) {}

    public record Section(String heading, List<String> body) {}
}
