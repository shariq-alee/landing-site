package com.shariq.shariqtech.model;

import java.util.List;

/**
 * Marketing, support and privacy content for one game, loaded from a JSON
 * file under data/. The copy mirrors each game's own App Store listing and
 * privacy policy, so the site and the store listing cannot drift apart.
 */
public record GameContent(
        String name,
        String fullName,
        String tagline,
        String promo,
        String intro,
        String heroImage,
        String heroImageKind,
        String heroImageAlt,
        List<String> description,
        Availability availability,
        String featuresTitle,
        List<Feature> features,
        String tableTitle,
        List<String> tableHeadings,
        List<Row> table,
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

    public record Row(String event, String points) {}

    public record Screenshot(String src, String alt, String caption) {}

    public record Support(String intro, String contactUrl, String contactLabel, List<Faq> faq) {}

    public record Faq(String question, String answer) {}

    public record Privacy(String lastUpdated, String summary, List<Section> sections) {}

    public record Section(String heading, List<String> body) {}
}
