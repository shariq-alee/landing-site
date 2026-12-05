package com.shariq.shariqtech.controller.glimmora;

import com.shariq.shariqtech.model.Glimmora;
import com.shariq.shariqtech.service.GlimmoraService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

/** The Glimmora product page at /glimmora, plus the data behind it. */
@Controller
public class GlimmoraController {

    private final GlimmoraService glimmoraService;

    public GlimmoraController(GlimmoraService glimmoraService) {
        this.glimmoraService = glimmoraService;
    }

    @GetMapping({"/glimmora", "/Glimmora"})
    public String page() {
        return "forward:/glimmora.html";
    }

    @GetMapping("/api/glimmora")
    @ResponseBody
    public Glimmora game() {
        return glimmoraService.content();
    }
}
