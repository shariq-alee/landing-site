package com.shariq.shariqtech.tracking;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * A deliberately small user-agent reader: browser family, operating system and
 * device type, plus a bot check. Good enough for "how many visitors were on
 * iPhone", without pulling in a parsing library. Order matters: in-app
 * browsers and Edge also claim to be Chrome and Safari.
 */
record UserAgentInfo(String browser, String os, String deviceType, boolean bot) {

    private static final Pattern BOT = Pattern.compile(
            "bot|crawl|spider|slurp|preview|facebookexternalhit|embedly|quora link|whatsapp|"
                    + "headless|lighthouse|pingdom|uptime|monitor|curl|wget|python-requests|httpclient|"
                    + "okhttp|java/|go-http|axios|postman|insomnia|scrapy|feedfetcher|validator",
            Pattern.CASE_INSENSITIVE);

    static UserAgentInfo parse(String ua) {
        if (ua == null || ua.isBlank()) return new UserAgentInfo(null, null, null, true);
        String s = ua.toLowerCase(Locale.ROOT);
        return new UserAgentInfo(browser(s), os(s), device(s), BOT.matcher(s).find());
    }

    private static String browser(String s) {
        if (s.contains("instagram")) return "Instagram in-app";
        if (s.contains("fban") || s.contains("fbav")) return "Facebook in-app";
        if (s.contains("linkedinapp")) return "LinkedIn in-app";
        if (s.contains("edg/") || s.contains("edga/") || s.contains("edgios/")) return "Edge";
        if (s.contains("opr/") || s.contains("opera")) return "Opera";
        if (s.contains("samsungbrowser")) return "Samsung Internet";
        if (s.contains("firefox/") || s.contains("fxios/")) return "Firefox";
        if (s.contains("chrome/") || s.contains("crios/")) return "Chrome";
        if (s.contains("safari/")) return "Safari";
        return "Other";
    }

    private static String os(String s) {
        if (s.contains("iphone") || s.contains("ipad") || s.contains("ipod")) return "iOS";
        if (s.contains("android")) return "Android";
        if (s.contains("windows")) return "Windows";
        if (s.contains("mac os x") || s.contains("macintosh")) return "macOS";
        if (s.contains("cros")) return "ChromeOS";
        if (s.contains("linux")) return "Linux";
        return "Other";
    }

    private static String device(String s) {
        if (s.contains("ipad") || s.contains("tablet") || (s.contains("android") && !s.contains("mobile"))) return "tablet";
        if (s.contains("mobi") || s.contains("iphone") || s.contains("ipod")) return "mobile";
        return "desktop";
    }
}
