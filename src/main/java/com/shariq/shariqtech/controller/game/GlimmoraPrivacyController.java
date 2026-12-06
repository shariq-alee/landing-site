package com.shariq.shariqtech.controller.game;

import com.shariq.shariqtech.model.GameContent;
import com.shariq.shariqtech.service.GameContentService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

/** Glimmora privacy policy - the public URL App Store Connect requires. */
@Controller
public class GlimmoraPrivacyController {

    private final GameContentService games;

    public GlimmoraPrivacyController(GameContentService games) {
        this.games = games;
    }

    @GetMapping("/glimmora/privacy")
    public String page() {
        return "forward:/glimmora-privacy.html";
    }

    @GetMapping("/api/glimmora/privacy")
    @ResponseBody
    public GameContent.Privacy data() {
        return games.glimmora().privacy();
    }
}
