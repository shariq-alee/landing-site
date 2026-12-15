package com.shariq.shariqtech.tracking;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * One event sent by /js/track.js. Everything here comes from the browser, so
 * every field is bounded and treated as untrusted text. The server adds the
 * network, location and device details itself.
 */
public record TrackRequest(
        @NotBlank @Pattern(regexp = "pageview|click|leave") String type,
        @NotBlank @Size(max = 500) @Pattern(regexp = "/.*") String path,
        @Size(max = 300) String title,
        @Size(max = 1000) String referrer,
        @Size(max = 1000) String linkUrl,
        @Size(max = 200) String linkText,
        @Size(max = 200) String utmSource,
        @Size(max = 200) String utmMedium,
        @Size(max = 200) String utmCampaign,
        @Size(max = 200) String utmTerm,
        @Size(max = 200) String utmContent,
        @Pattern(regexp = UUID) String visitorId,
        @Pattern(regexp = UUID) String sessionId,
        Boolean newVisitor,
        @Size(max = 35) String language,
        @Size(max = 64) String timezone,
        @Min(0) @Max(20000) Integer screenWidth,
        @Min(0) @Max(20000) Integer screenHeight,
        @Min(0) @Max(20000) Integer viewportWidth,
        @Min(0) @Max(20000) Integer viewportHeight,
        @Min(0) @Max(86_400_000) Integer engagedMs,
        @Min(0) @Max(100) Integer scrollPct
) {
    static final String UUID = "[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}";
}
