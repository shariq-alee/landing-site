package com.shariq.shariqtech.controller.gaming;

import com.shariq.shariqtech.model.GamingPost;
import com.shariq.shariqtech.service.GamingService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

/**
 * The gaming page and the data behind it. The page renders itself from the
 * endpoint, so the two can never disagree.
 *
 * Page: /gaming        API: /api/gaming
 */
@Controller
public class GamingController {

    private final GamingService service;

    public GamingController(GamingService service) {
        this.service = service;
    }

    @GetMapping({"/gaming", "/Gaming"})
    public String page() {
        return "forward:/gaming.html";
    }

    @GetMapping("/api/gaming")
    @ResponseBody
    public GamingPost feed() {
        return service.content();
    }
}
