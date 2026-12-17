package com.campus.esports.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Configuration properties controlling JSON persistence file location.
 */
@Component
@ConfigurationProperties(prefix = "app.storage")
public class StorageProperties {

    private String file = "data/store.json";

    /**
     * Returns the path to the JSON persistence file.
     *
     * @return storage file path
     */
    public String getFile() {
        return file;
    }

    /**
     * Sets the path to the JSON persistence file.
     *
     * @param file storage file path
     */
    public void setFile(String file) {
        if (file != null && !file.isBlank()) {
            this.file = file.trim();
        }
    }
}
