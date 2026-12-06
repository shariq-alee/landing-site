package com.shariq.shariqtech.controller.game;

import com.shariq.shariqtech.model.GameContent;
import com.shariq.shariqtech.service.GameContentService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

/** 2 Sharks privacy policy - the public URL App Store Connect requires. */
@Controller
public class TwoSharksPrivacyController {

    private final GameContentService games;

    public TwoSharksPrivacyController(GameContentService games) {
        this.games = games;
    }

    @GetMapping("/2-sharks/privacy")
    public String page() {
        return "forward:/two-sharks-privacy.html";
    }

    @GetMapping("/api/2-sharks/privacy")
    @ResponseBody
    public GameContent.Privacy data() {
        return games.twoSharks().privacy();
    }
}
