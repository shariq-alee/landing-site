package com.shariq.shariqtech.controller.game;

import com.shariq.shariqtech.model.GameContent;
import com.shariq.shariqtech.service.GameContentService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

/** Glimmora support page - the URL the App Store listing points at. */
@Controller
public class GlimmoraSupportController {

    private final GameContentService games;

    public GlimmoraSupportController(GameContentService games) {
        this.games = games;
    }

    @GetMapping("/glimmora/support")
    public String page() {
        return "forward:/glimmora-support.html";
    }

    @GetMapping("/api/glimmora/support")
    @ResponseBody
    public GameContent.Support data() {
        return games.glimmora().support();
    }
}
