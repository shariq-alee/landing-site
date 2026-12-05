package com.shariq.shariqtech.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shariq.shariqtech.model.Glimmora;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.IOException;

/**
 * Loads the Glimmora content once at startup. Editing data/glimmora.json is
 * enough to change the marketing page, the support answers or the privacy
 * policy - no code change needed.
 */
@Service
public class GlimmoraService {

    private final Glimmora content;

    public GlimmoraService() throws IOException {
        this.content = new ObjectMapper()
                .readValue(new ClassPathResource("data/glimmora.json").getInputStream(), Glimmora.class);
    }

    public Glimmora content() {
        return content;
    }

    public Glimmora.Support support() {
        return content.support();
    }

    public Glimmora.Privacy privacy() {
        return content.privacy();
    }
}
