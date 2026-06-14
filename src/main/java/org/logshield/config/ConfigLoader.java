package org.logshield.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.File;
import java.io.IOException;

public class ConfigLoader {
    private static final ObjectMapper objectMapper = new ObjectMapper();

    public static AppConfig load(String path) throws IOException {
        File configFile = new File(path);
        if (!configFile.exists()) {
            throw new IOException("Configuration file not found at: " + configFile.getAbsolutePath());
        }
        return objectMapper.readValue(configFile, AppConfig.class);
    }
}
