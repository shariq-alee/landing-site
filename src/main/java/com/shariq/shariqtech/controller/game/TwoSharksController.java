package com.shariq.shariqtech.controller.game;

import com.shariq.shariqtech.model.GameContent;
import com.shariq.shariqtech.service.GameContentService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

/** 2 Sharks product page. */
@Controller
public class TwoSharksController {

    private final GameContentService games;

    public TwoSharksController(GameContentService games) {
        this.games = games;
    }

    @GetMapping({"/2-sharks", "/2-Sharks"})
    public String page() {
        return "forward:/two-sharks.html";
    }

    @GetMapping("/api/2-sharks")
    @ResponseBody
    public GameContent game() {
        return games.twoSharks();
    }
}
