package com.skillswap.model;

import java.io.Serializable;
import java.util.Date;

public class Rating implements Serializable {
    private String id;
    private String skillId;
    private String reviewerUserId;
    private int rating; // 1-5
    private String comment;
    private Date createdDate;

    public Rating() {}

    public Rating(String id, String skillId, String reviewerUserId, int rating, String comment) {
        this.id = id;
        this.skillId = skillId;
        this.reviewerUserId = reviewerUserId;
        this.rating = rating;
        this.comment = comment;
        this.createdDate = new Date();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getSkillId() { return skillId; }
    public void setSkillId(String skillId) { this.skillId = skillId; }

    public String getReviewerUserId() { return reviewerUserId; }
    public void setReviewerUserId(String reviewerUserId) { this.reviewerUserId = reviewerUserId; }

    public int getRating() { return rating; }
    public void setRating(int rating) { this.rating = rating; }

    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }

    public Date getCreatedDate() { return createdDate; }
    public void setCreatedDate(Date createdDate) { this.createdDate = createdDate; }
}
