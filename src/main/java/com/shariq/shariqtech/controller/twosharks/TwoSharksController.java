package com.shariq.shariqtech.controller.twosharks;

import com.shariq.shariqtech.model.Glimmora;
import com.shariq.shariqtech.model.TwoSharks;
import com.shariq.shariqtech.service.TwoSharksService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

/**
 * The 2 Sharks pages and the data behind them. Each page renders itself from
 * its endpoint, so the page and the API can never disagree.
 *
 * Pages:  /two-sharks, /two-sharks/support, /two-sharks/privacy (also under /2-sharks)
 * API:    /api/two-sharks, /api/two-sharks/support, /api/two-sharks/privacy,
 *         /api/two-sharks/sharks, /api/two-sharks/biomes
 */
@Controller
public class TwoSharksController {

    private final TwoSharksService service;

    public TwoSharksController(TwoSharksService service) {
        this.service = service;
    }

    @GetMapping({"/two-sharks", "/Two-Sharks", "/2-sharks", "/2-Sharks"})
    public String page() {
        return "forward:/two-sharks.html";
    }

    /** App Store "Support URL". */
    @GetMapping({"/two-sharks/support", "/2-sharks/support"})
    public String supportPage() {
        return "forward:/two-sharks-support.html";
    }

    /** App Store "Privacy Policy URL". */
    @GetMapping({"/two-sharks/privacy", "/2-sharks/privacy"})
    public String privacyPage() {
        return "forward:/two-sharks-privacy.html";
    }

    @GetMapping("/api/two-sharks")
    @ResponseBody
    public TwoSharks game() {
        return service.content();
    }

    @GetMapping("/api/two-sharks/support")
    @ResponseBody
    public Glimmora.Support support() {
        return service.support();
    }

    @GetMapping("/api/two-sharks/privacy")
    @ResponseBody
    public Glimmora.Privacy privacy() {
        return service.privacy();
    }

    @GetMapping("/api/two-sharks/sharks")
    @ResponseBody
    public List<TwoSharks.Shark> sharks() {
        return service.sharks();
    }

    @GetMapping("/api/two-sharks/biomes")
    @ResponseBody
    public List<TwoSharks.Biome> biomes() {
        return service.biomes();
    }
}
