package com.shariq.shariqtech.controller.game;

import com.shariq.shariqtech.model.GameContent;
import com.shariq.shariqtech.service.GameContentService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

/** 2 Sharks support page - the URL the App Store listing points at. */
@Controller
public class TwoSharksSupportController {

    private final GameContentService games;

    public TwoSharksSupportController(GameContentService games) {
        this.games = games;
    }

    @GetMapping("/2-sharks/support")
    public String page() {
        return "forward:/two-sharks-support.html";
    }

    @GetMapping("/api/2-sharks/support")
    @ResponseBody
    public GameContent.Support data() {
        return games.twoSharks().support();
    }
}
