package com.shariq.shariqtech.controller.glimmora;

import com.shariq.shariqtech.model.Glimmora;
import com.shariq.shariqtech.service.GlimmoraService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

/** Glimmora support page at /glimmora/support - the URL the App Store listing points at. */
@Controller
public class GlimmoraSupportController {

    private final GlimmoraService glimmoraService;

    public GlimmoraSupportController(GlimmoraService glimmoraService) {
        this.glimmoraService = glimmoraService;
    }

    @GetMapping("/glimmora/support")
    public String page() {
        return "forward:/glimmora-support.html";
    }

    @GetMapping("/api/glimmora/support")
    @ResponseBody
    public Glimmora.Support support() {
        return glimmoraService.support();
    }
}
