package tn.esprit.backend.config;

import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CorsConfigTest {

    static class TestRegistry extends CorsRegistry {
        CorsConfiguration configuration() {
            return getCorsConfigurations().get("/**");
        }
    }

    @Test
    void shouldConfigureAllowedOriginsAndMethods() {
        CorsConfig config = new CorsConfig();

        ReflectionTestUtils.setField(
            config,
            "allowedOrigins",
            new String[]{"http://localhost:4200"}
        );

        TestRegistry registry = new TestRegistry();
        config.addCorsMappings(registry);

        CorsConfiguration cors = registry.configuration();

        assertNotNull(cors);

        assertEquals(
            List.of("http://localhost:4200"),
            cors.getAllowedOrigins()
        );

        assertEquals(
            List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"),
            cors.getAllowedMethods()
        );

        assertEquals(
            List.of("Content-Type", "Authorization"),
            cors.getAllowedHeaders()
        );

        assertEquals(Boolean.FALSE, cors.getAllowCredentials());
        assertEquals(Long.valueOf(3600), cors.getMaxAge());
    }

    @Test
    void shouldRejectUnauthorizedOrigin() {
        CorsConfig config = new CorsConfig();

        ReflectionTestUtils.setField(
            config,
            "allowedOrigins",
            new String[]{"http://localhost:4200"}
        );

        TestRegistry registry = new TestRegistry();
        config.addCorsMappings(registry);

        CorsConfiguration cors = registry.configuration();

        assertNotNull(cors);
        assertNull(cors.checkOrigin("https://unauthorized.example"));
        assertEquals(
            "http://localhost:4200",
            cors.checkOrigin("http://localhost:4200")
        );
    }
}
