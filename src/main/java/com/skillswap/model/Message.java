package com.skillswap.model;

import java.io.Serializable;
import java.util.Date;

public class Message implements Serializable {
    private String id;
    private String fromUserId;
    private String toUserId;
    private String text;
    private Date createdDate;

    public Message() {}

    public Message(String id, String fromUserId, String toUserId, String text) {
        this.id = id;
        this.fromUserId = fromUserId;
        this.toUserId = toUserId;
        this.text = text;
        this.createdDate = new Date();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getFromUserId() { return fromUserId; }
    public void setFromUserId(String fromUserId) { this.fromUserId = fromUserId; }

    public String getToUserId() { return toUserId; }
    public void setToUserId(String toUserId) { this.toUserId = toUserId; }

    public String getText() { return text; }
    public void setText(String text) { this.text = text; }

    public Date getCreatedDate() { return createdDate; }
    public void setCreatedDate(Date createdDate) { this.createdDate = createdDate; }
}
