package com.skillswap.model;

import java.io.Serializable;
import java.util.Date;

public class Notification implements Serializable {
    private String id;
    private String userId;
    private String type; // SESSION_REQUEST, SESSION_UPDATE, NEW_MESSAGE, NEW_REVIEW, BADGE_AWARDED, CREDIT_UPDATE
    private String title;
    private String message;
    private boolean isRead;
    private String linkTo;
    private String relatedEntityId;
    private Date createdDate;

    public Notification() {}

    public Notification(String id, String userId, String type, String title, String message, String linkTo, String relatedEntityId) {
        this.id = id;
        this.userId = userId;
        this.type = type;
        this.title = title;
        this.message = message;
        this.isRead = false;
        this.linkTo = linkTo;
        this.relatedEntityId = relatedEntityId;
        this.createdDate = new Date();
    }

    // Getters and setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public boolean isRead() { return isRead; }
    public void setRead(boolean read) { isRead = read; }

    public String getLinkTo() { return linkTo; }
    public void setLinkTo(String linkTo) { this.linkTo = linkTo; }

    public String getRelatedEntityId() { return relatedEntityId; }
    public void setRelatedEntityId(String relatedEntityId) { this.relatedEntityId = relatedEntityId; }

    public Date getCreatedDate() { return createdDate; }
    public void setCreatedDate(Date createdDate) { this.createdDate = createdDate; }
}
