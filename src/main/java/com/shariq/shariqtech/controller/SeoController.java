package com.shariq.shariqtech.controller;

import com.shariq.shariqtech.model.BlogPost;
import com.shariq.shariqtech.service.BlogService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.HtmlUtils;

import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Files for search engines and AI assistants, built from the same blog data the
 * site uses, so a new article in data/blogs.json appears here without any edits.
 *
 * <p>The article pages render in the browser, and many AI crawlers don't run
 * JavaScript. /llms.txt (a summary with links) and /llms-full.txt (every article
 * as plain text) give them the content directly.
 */
@RestController
public class SeoController {

    static final String SITE = "https://shariq.tech";

    private static final MediaType TEXT = new MediaType(MediaType.TEXT_PLAIN, StandardCharsets.UTF_8);
    private static final MediaType XML = new MediaType(MediaType.APPLICATION_XML, StandardCharsets.UTF_8);

    private static final List<String> TOPIC_PATHS = List.of(
            "/enterprise-ai", "/aws", "/java", "/kubernetes", "/docker",
            "/databases", "/messaging", "/package-management");

    private static final String ABOUT = """
            # Shariq Tech

            > Shariq Tech is the independent practice of Shariq, a software engineer, \
            AWS Certified Developer – Associate and AWS Certified AI Practitioner. Shariq builds Java and Spring Boot backends and complex \
            enterprise systems, adds enterprise AI features, \
            designs and tunes databases, builds native iOS and Android apps, runs them on Kubernetes (including Amazon EKS) and AWS, reviews and modernizes \
            existing systems, and adds Apple Pay and Google Pay to websites, online stores and apps. \
            Shariq Tech works remotely with startups and enterprises in the United States.

            ## Services

            - Backend and API development: REST and reactive APIs in Java and Spring Boot, with clear domain boundaries and test coverage.
            - iOS app development: native iPhone apps in Swift and SwiftUI, built together with their backend, including sign-in, Apple Pay, push notifications, TestFlight and App Store release.
            - Android app development: native Android apps in Kotlin and Jetpack Compose, built together with their backend, including sign-in, Google Pay, push notifications and Google Play release.
            - Databases: schema design, migrations, indexing, query tuning, backups and replication in PostgreSQL, MySQL, MongoDB and Redis.
            - Enterprise and complex systems: microservices and event-driven systems on Kafka, integrations with ERPs, payment gateways and third-party APIs, and multi-tenant platforms with security and audit trails.
            - Enterprise AI: AI features inside existing systems, such as document search and assistants (RAG) and agents that call internal APIs, with guardrails, evaluation and cost limits.
            - Cloud and Kubernetes: Docker images, Kubernetes and Amazon EKS deployments, Helm charts and CI/CD pipelines.
            - Architecture and consulting: system design reviews, legacy modernization, and dependency and security remediation.
            - Apple Pay and Google Pay integration: wallet checkout for Shopify, WooCommerce and custom websites through Stripe, Braintree, Square or Adyen (including domain verification), inside iOS and Android apps, and through payment links and QR codes.
            - MVP development: a working first version of a product (backend, database and iOS or Android app) deployed on AWS and built to grow.

            ## Working together

            - Discovery sprint (1-2 weeks): a written plan, a technical design and a fixed quote for the build.
            - Fixed-scope build (typically 6-16 weeks): an MVP, service, mobile app or migration for an agreed scope and price, with a demo every week.
            - Fractional engineer (monthly): ongoing senior backend, mobile and cloud help without a full-time hire.
            - Every engagement: the client owns all code and IP, NDA on request, weekly demo and written update, calls in US business hours, code in the client's GitHub and AWS account, documented handover.

            ## How to get in touch

            Use the contact form at https://shariq.tech/#contact. Shariq reads every message and replies within a couple of days; the first discovery call is free.

            """;

    private final BlogService blogService;

    public SeoController(BlogService blogService) {
        this.blogService = blogService;
    }

    @GetMapping("/robots.txt")
    public ResponseEntity<String> robots() {
        String body = """
                User-agent: *
                Allow: /
                Disallow: /api/

                Sitemap: %s/sitemap.xml
                """.formatted(SITE);
        return ResponseEntity.ok().contentType(TEXT).body(body);
    }

    /**
     * Google AdMob reads this from the site listed on the app's App Store page to
     * confirm the apps that may sell ads for this publisher, so it has to be served
     * from the site root as plain text.
     */
    @GetMapping("/app-ads.txt")
    public ResponseEntity<String> appAds() {
        String body = "google.com, pub-4875319615611959, DIRECT, f08c47fec0942fa0\n";
        return ResponseEntity.ok().contentType(TEXT).body(body);
    }

    @GetMapping("/sitemap.xml")
    public ResponseEntity<String> sitemap() {
        StringBuilder xml = new StringBuilder("""
                <?xml version="1.0" encoding="UTF-8"?>
                <urlset xmlns="http://www.sitemaps.org/schemas/sitemap/0.9">
                """);
        String latest = blogService.findAll().isEmpty() ? null
                : blogService.findAll().get(0).publishedAt().toString();
        url(xml, SITE + "/", latest);
        url(xml, SITE + "/blog.html", latest);
        TOPIC_PATHS.forEach(path -> url(xml, SITE + path, null));
        for (BlogPost post : blogService.findAll()) {
            url(xml, postUrl(post), post.publishedAt().toString());
        }
        url(xml, SITE + "/glimmora.html", null);
        url(xml, SITE + "/two-sharks", null);
        url(xml, SITE + "/two-sharks/support", null);
        url(xml, SITE + "/two-sharks/privacy", null);
        url(xml, SITE + "/privacy.html", null);
        xml.append("</urlset>\n");
        return ResponseEntity.ok().contentType(XML).body(xml.toString());
    }

    @GetMapping("/llms.txt")
    public ResponseEntity<String> llms() {
        StringBuilder text = new StringBuilder(ABOUT).append("## Articles\n\n");
        for (BlogPost post : blogService.findAll()) {
            text.append("- [").append(post.title()).append("](").append(postUrl(post)).append("): ")
                    .append(post.excerpt()).append('\n');
        }
        text.append("\n## Optional\n\n- [All articles as plain text](").append(SITE).append("/llms-full.txt)\n");
        return ResponseEntity.ok().contentType(TEXT).body(text.toString());
    }

    @GetMapping("/llms-full.txt")
    public ResponseEntity<String> llmsFull() {
        StringBuilder text = new StringBuilder(ABOUT);
        for (BlogPost post : blogService.findAll()) {
            text.append("---\n\n# ").append(post.title()).append("\n\n")
                    .append("URL: ").append(postUrl(post)).append('\n')
                    .append("Author: ").append(post.author()).append(" · Published: ").append(post.publishedAt())
                    .append(" · Tags: ").append(String.join(", ", post.tags())).append("\n\n")
                    .append(toPlainText(post.content())).append("\n\n");
        }
        return ResponseEntity.ok().contentType(TEXT).body(text.toString());
    }

    static String postUrl(BlogPost post) {
        return SITE + "/post.html?slug=" + post.slug();
    }

    private static void url(StringBuilder xml, String loc, String lastmod) {
        xml.append("  <url><loc>").append(HtmlUtils.htmlEscape(loc)).append("</loc>");
        if (lastmod != null) {
            xml.append("<lastmod>").append(lastmod).append("</lastmod>");
        }
        xml.append("</url>\n");
    }

    /** Turns article HTML into readable text: headings and paragraphs on their own lines. */
    static String toPlainText(String html) {
        String text = html
                .replaceAll("(?i)<h([1-6])[^>]*>", "\n## ")
                .replaceAll("(?i)<li[^>]*>", "\n- ")
                .replaceAll("(?i)</(p|h[1-6]|blockquote|pre|ul|ol)>", "\n")
                .replaceAll("(?i)<br\\s*/?>", "\n")
                .replaceAll("<[^>]+>", "");
        return HtmlUtils.htmlUnescape(text).replaceAll("\n{3,}", "\n\n").strip();
    }
}
