package com.campus.ai.dto;

public class GenerateDescriptionResponse {
    private String title;
    private String description;
    private boolean fake;

    public GenerateDescriptionResponse() {}

    public GenerateDescriptionResponse(String title, String description, boolean fake) {
        this.title = title;
        this.description = description;
        this.fake = fake;
    }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public boolean isFake() { return fake; }
    public void setFake(boolean fake) { this.fake = fake; }
}
