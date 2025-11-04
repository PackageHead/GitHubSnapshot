package com.githuborgsnapshot.config;

import org.junit.jupiter.api.Test;
import org.springframework.web.servlet.config.annotation.CorsRegistry;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

class WebConfigTest {

    @Test
    void addCorsMappings_ShouldNotThrowAnyException() {
        WebConfig config = new WebConfig();
        CorsRegistry registry = new CorsRegistry();

        assertDoesNotThrow(() -> config.addCorsMappings(registry));
    }
}
