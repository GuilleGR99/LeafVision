package com.leafvision.ui.model;

import java.io.File;
import java.time.LocalDateTime;

public class IdentificationResult {

    private final String commonName;
    private final String scientificName;
    private final String description;
    private final double confidence;
    private final File imageFile;
    private final int imageWidth;
    private final int imageHeight;
    private final String username;
    private final String modelVersion;
    private final LocalDateTime createdAt;

    public IdentificationResult(String commonName, String scientificName,
                                String description, double confidence,
                                File imageFile, int imageWidth, int imageHeight,
                                String username, String modelVersion,
                                LocalDateTime createdAt) {

        this.commonName = commonName;
        this.scientificName = scientificName;
        this.description = description;
        this.confidence = confidence;
        this.imageFile = imageFile;
        this.imageWidth = imageWidth;
        this.imageHeight = imageHeight;
        this.username = username;
        this.modelVersion = modelVersion;
        this.createdAt = createdAt;
    }

    public String getCommonName() {
        return commonName;
    }

    public String getScientificName() {
        return scientificName;
    }

    public String getDescription() {
        return description;
    }

    // Valor entre 0 y 1
    public double getConfidence() {
        return confidence;
    }

    public File getImageFile() {
        return imageFile;
    }

    public int getImageWidth() {
        return imageWidth;
    }

    public int getImageHeight() {
        return imageHeight;
    }

    public String getUsername() {
        return username;
    }

    public String getModelVersion() {
        return modelVersion;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
