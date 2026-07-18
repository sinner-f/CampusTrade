package com.campus.file.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "file")
public class FileStorageProperties {
    private String uploadRoot = "../uploads";
    private long maxSizeBytes = 5 * 1024 * 1024L;

    public String getUploadRoot() { return uploadRoot; }
    public void setUploadRoot(String uploadRoot) { this.uploadRoot = uploadRoot; }
    public long getMaxSizeBytes() { return maxSizeBytes; }
    public void setMaxSizeBytes(long maxSizeBytes) { this.maxSizeBytes = maxSizeBytes; }
}
