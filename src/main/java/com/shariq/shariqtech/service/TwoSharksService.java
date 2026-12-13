package com.shariq.shariqtech.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shariq.shariqtech.model.Glimmora;
import com.shariq.shariqtech.model.TwoSharks;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.List;

/**
 * Loads the 2 Sharks content once at startup. Editing data/two-sharks.json is
 * enough to change the product page, the support answers or the privacy
 * policy - no code change needed.
 */
@Service
public class TwoSharksService {

    private final TwoSharks content;

    public TwoSharksService() throws IOException {
        this.content = new ObjectMapper()
                .readValue(new ClassPathResource("data/two-sharks.json").getInputStream(), TwoSharks.class);
    }

    public TwoSharks content() {
        return content;
    }

    public Glimmora.Support support() {
        return content.support();
    }

    public Glimmora.Privacy privacy() {
        return content.privacy();
    }

    public List<TwoSharks.Shark> sharks() {
        return content.sharks();
    }

    public List<TwoSharks.Biome> biomes() {
        return content.biomes();
    }
}
