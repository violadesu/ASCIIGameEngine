package dev.viola.engine;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Loads {@code game.properties} from the classpath. Missing or invalid values
 * fall back to built-in defaults, so the game always boots.
 */
public final class Config {

    private static final Logger log = LogManager.getLogger(Config.class);
    private static final String RESOURCE = "game.properties";

    private final Properties props = new Properties();

    public static Config load() {
        Config config = new Config();
        try (InputStream in = Config.class.getClassLoader().getResourceAsStream(RESOURCE)) {
            if (in != null) {
                config.props.load(in);
                log.info("Loaded {}", RESOURCE);
            } else {
                log.warn("{} not found, using defaults", RESOURCE);
            }
        } catch (IOException e) {
            log.warn("Failed to read {}, using defaults", RESOURCE, e);
        }
        return config;
    }

    public int windowWidth() {
        return getInt("window.width", 1536);
    }

    public int windowHeight() {
        return getInt("window.height", 864);
    }

    public int hudColumns() {
        return getInt("hud.columns", 20);
    }

    public int borderPixels() {
        return getInt("border.pixels", 0);
    }

    public int defaultZoom() {
        return getInt("zoom.default", 2);
    }

    private int getInt(String key, int fallback) {
        String value = props.getProperty(key);
        if (value == null) {
            return fallback;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            log.warn("Invalid integer for {}: '{}', using {}", key, value, fallback);
            return fallback;
        }
    }
}
