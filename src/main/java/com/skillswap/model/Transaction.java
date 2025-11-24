package com.skillswap.model;

import java.io.Serializable;
import java.util.Date;

public class Transaction implements Serializable {
    private String id;
    private String studentId;
    private String tutorId;
    private String skillId;
    private double hours;
    private int credits;
    private String sessionDate; // YYYY-MM-DD
    private String sessionTime; // HH:MM
    private String notes;
    private String status; // pending, accepted, rejected, completed, cancelled, disputed
    private Date createdDate;
    private Date updatedDate;

    public Transaction() {}

    public Transaction(String id, String studentId, String tutorId, String skillId, double hours, int credits, String sessionDate, String sessionTime, String notes) {
        this.id = id;
        this.studentId = studentId;
        this.tutorId = tutorId;
        this.skillId = skillId;
        this.hours = hours;
        this.credits = credits;
        this.sessionDate = sessionDate;
        this.sessionTime = sessionTime;
        this.notes = notes;
        this.status = "pending";
        this.createdDate = new Date();
        this.updatedDate = new Date();
    }

    // Getters and setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }

    public String getTutorId() { return tutorId; }
    public void setTutorId(String tutorId) { this.tutorId = tutorId; }

    public String getSkillId() { return skillId; }
    public void setSkillId(String skillId) { this.skillId = skillId; }

    public double getHours() { return hours; }
    public void setHours(double hours) { this.hours = hours; }

    public int getCredits() { return credits; }
    public void setCredits(int credits) { this.credits = credits; }

    public String getSessionDate() { return sessionDate; }
    public void setSessionDate(String sessionDate) { this.sessionDate = sessionDate; }

    public String getSessionTime() { return sessionTime; }
    public void setSessionTime(String sessionTime) { this.sessionTime = sessionTime; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Date getCreatedDate() { return createdDate; }
    public void setCreatedDate(Date createdDate) { this.createdDate = createdDate; }

    public Date getUpdatedDate() { return updatedDate; }
    public void setUpdatedDate(Date updatedDate) { this.updatedDate = updatedDate; }
}
