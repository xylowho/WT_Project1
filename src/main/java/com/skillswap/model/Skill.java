package com.skillswap.model;

import java.io.Serializable;
import java.util.Date;

public class Skill implements Serializable {
    private String id;
    private String title;
    private String description;
    private String category;
    private int hourlyRate;
    private String skillLevel;
    private String tags; // comma-separated
    private boolean isActive;
    private String createdByUserId;
    private Date createdDate;
    private Date updatedDate;

    public Skill() {}

    public Skill(String id, String title, String description, String category, int hourlyRate, String skillLevel, String tags, String createdByUserId) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.category = category;
        this.hourlyRate = hourlyRate;
        this.skillLevel = skillLevel;
        this.tags = tags;
        this.isActive = true;
        this.createdByUserId = createdByUserId;
        this.createdDate = new Date();
        this.updatedDate = new Date();
    }

    // Getters and setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public int getHourlyRate() { return hourlyRate; }
    public void setHourlyRate(int hourlyRate) { this.hourlyRate = hourlyRate; }

    public String getSkillLevel() { return skillLevel; }
    public void setSkillLevel(String skillLevel) { this.skillLevel = skillLevel; }

    public String getTags() { return tags; }
    public void setTags(String tags) { this.tags = tags; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }

    public String getCreatedByUserId() { return createdByUserId; }
    public void setCreatedByUserId(String createdByUserId) { this.createdByUserId = createdByUserId; }

    public Date getCreatedDate() { return createdDate; }
    public void setCreatedDate(Date createdDate) { this.createdDate = createdDate; }

    public Date getUpdatedDate() { return updatedDate; }
    public void setUpdatedDate(Date updatedDate) { this.updatedDate = updatedDate; }

    @Override
    public String toString() {
        return "Skill{" +
                "id='" + id + '\'' +
                ", title='" + title + '\'' +
                ", category='" + category + '\'' +
                ", hourlyRate=" + hourlyRate +
                '}';
    }
}