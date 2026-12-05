package com.shariq.shariqtech.controller.glimmora;

import com.shariq.shariqtech.model.Glimmora;
import com.shariq.shariqtech.service.GlimmoraService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

/**
 * Glimmora privacy policy at /glimmora/privacy. App Store Connect requires a
 * public privacy policy URL, and this is it; the page renders whatever this
 * endpoint returns, so the two can never disagree.
 */
@Controller
public class GlimmoraPrivacyController {

    private final GlimmoraService glimmoraService;

    public GlimmoraPrivacyController(GlimmoraService glimmoraService) {
        this.glimmoraService = glimmoraService;
    }

    @GetMapping("/glimmora/privacy")
    public String page() {
        return "forward:/glimmora-privacy.html";
    }

    @GetMapping("/api/glimmora/privacy")
    @ResponseBody
    public Glimmora.Privacy privacy() {
        return glimmoraService.privacy();
    }
}
