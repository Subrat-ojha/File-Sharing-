package com.fileshare.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.List;

@Data
@Component
@ConfigurationProperties(prefix = "app.storage")
public class StorageProperties {
    private String location;
    private String maxFileSize;
    private List<String> allowedMimeTypes;
    private int linkExpirationHours;
    private String cleanupCron;
}
