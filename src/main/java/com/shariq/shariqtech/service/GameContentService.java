package com.shariq.shariqtech.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shariq.shariqtech.model.GameContent;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.IOException;

/**
 * Loads each game's content once at startup. Editing the JSON under data/ is
 * enough to change a marketing page, its support answers or its privacy
 * policy - no code change needed.
 */
@Service
public class GameContentService {

    private final GameContent glimmora;
    private final GameContent twoSharks;

    public GameContentService() throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        this.glimmora = load(mapper, "data/glimmora.json");
        this.twoSharks = load(mapper, "data/two-sharks.json");
    }

    private static GameContent load(ObjectMapper mapper, String path) throws IOException {
        return mapper.readValue(new ClassPathResource(path).getInputStream(), GameContent.class);
    }

    public GameContent glimmora() {
        return glimmora;
    }

    public GameContent twoSharks() {
        return twoSharks;
    }
}
