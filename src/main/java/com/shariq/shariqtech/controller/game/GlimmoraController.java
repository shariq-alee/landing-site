package com.shariq.shariqtech.controller.game;

import com.shariq.shariqtech.model.GameContent;
import com.shariq.shariqtech.service.GameContentService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

/** Glimmora product page. */
@Controller
public class GlimmoraController {

    private final GameContentService games;

    public GlimmoraController(GameContentService games) {
        this.games = games;
    }

    @GetMapping({"/glimmora", "/Glimmora"})
    public String page() {
        return "forward:/glimmora.html";
    }

    @GetMapping("/api/glimmora")
    @ResponseBody
    public GameContent game() {
        return games.glimmora();
    }
}
