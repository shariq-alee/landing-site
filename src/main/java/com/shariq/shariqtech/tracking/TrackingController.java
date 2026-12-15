package com.shariq.shariqtech.tracking;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * POST /api/track receives page views and link clicks from /js/track.js.
 *
 * <p>The client IP comes from Cloudflare's CF-Connecting-IP header when the
 * request came through Cloudflare, otherwise from X-Forwarded-For (Railway's
 * proxy) or the socket. Each address may send at most {@value #MAX_PER_MINUTE}
 * events a minute, so a script cannot flood the table.
 */
@RestController
public class TrackingController {

    static final int MAX_PER_MINUTE = 120;

    private final TrackingService tracking;
    private final Map<String, long[]> windows = new ConcurrentHashMap<>();

    public TrackingController(TrackingService tracking) {
        this.tracking = tracking;
    }

    @PostMapping(value = "/api/track", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Void> track(@Valid @RequestBody TrackRequest event, HttpServletRequest request) {
        // Browsers that ask not to be tracked are not, even if an old script still sends events.
        if ("1".equals(request.getHeader("DNT")) || "1".equals(request.getHeader("Sec-GPC"))) {
            return ResponseEntity.noContent().build();
        }
        String ip = clientIp(request);
        if (!allow(ip)) {
            return ResponseEntity.status(429).build();
        }
        tracking.record(event, new TrackingService.Origin(
                ip,
                request.getHeader("CF-IPCountry"),
                request.getHeader("CF-Region"),
                request.getHeader("CF-IPCity"),
                request.getHeader("User-Agent")));
        return ResponseEntity.noContent().build();
    }

    static String clientIp(HttpServletRequest request) {
        String cf = request.getHeader("CF-Connecting-IP");
        if (cf != null && !cf.isBlank()) return cf.trim();
        String xff = request.getHeader("X-Forwarded-For");
        if (xff != null && !xff.isBlank()) return xff.split(",")[0].trim();
        return request.getRemoteAddr();
    }

    /** A fixed one-minute window per address; old windows are dropped as the map grows. */
    private boolean allow(String ip) {
        long minute = System.currentTimeMillis() / 60_000;
        if (windows.size() > 50_000) windows.entrySet().removeIf(e -> e.getValue()[0] != minute);
        long[] w = windows.compute(ip == null ? "?" : ip, (k, v) ->
                v == null || v[0] != minute ? new long[]{minute, 1} : new long[]{minute, v[1] + 1});
        return w[1] <= MAX_PER_MINUTE;
    }
}
