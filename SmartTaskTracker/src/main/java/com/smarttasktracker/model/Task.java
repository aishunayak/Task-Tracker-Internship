package com.smarttasktracker.model;

import java.sql.Timestamp;
import java.util.List;
import java.util.ArrayList;

public class Task {
    private int id;
    private String title;
    private String description;
    private String filePath;
    private Timestamp startDate;
    private Timestamp endDate;
    private String assignmentType;
    private Integer createdBy;
    private Timestamp createdAt;
    private Timestamp updatedAt;
    private String status;
    private String priority;
    private int points;
    private boolean isTrashed;

    // Creator details
    private String creatorName;
    private String creatorEmail;

    // NEW: Assigned members
    private List<User> assignedMembers;
    private String assignedMembersNames; // Comma-separated names for display

    public Task() {
        this.assignedMembers = new ArrayList<>();
    }

    // ... (keep all your existing getters and setters)

    // NEW: Getters and Setters for assigned members
    public List<User> getAssignedMembers() {
        return assignedMembers;
    }

    public void setAssignedMembers(List<User> assignedMembers) {
        this.assignedMembers = assignedMembers;
    }

    public String getAssignedMembersNames() {
        return assignedMembersNames;
    }

    public void setAssignedMembersNames(String assignedMembersNames) {
        this.assignedMembersNames = assignedMembersNames;
    }

    // Existing getters/setters (keep them all)
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getFilePath() { return filePath; }
    public void setFilePath(String filePath) { this.filePath = filePath; }

    public Timestamp getStartDate() { return startDate; }
    public void setStartDate(Timestamp startDate) { this.startDate = startDate; }

    public Timestamp getEndDate() { return endDate; }
    public void setEndDate(Timestamp endDate) { this.endDate = endDate; }

    public String getAssignmentType() { return assignmentType; }
    public void setAssignmentType(String assignmentType) { this.assignmentType = assignmentType; }

    public int getCreatedBy() { return createdBy; }
    public void setCreatedBy(int createdBy) { this.createdBy = createdBy; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public Timestamp getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Timestamp updatedAt) { this.updatedAt = updatedAt; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }

    public int getPoints() { return points; }
    public void setPoints(int points) { this.points = points; }

    public boolean isTrashed() { return isTrashed; }
    public void setTrashed(boolean trashed) { isTrashed = trashed; }

    public String getCreatorName() { return creatorName; }
    public void setCreatorName(String creatorName) { this.creatorName = creatorName; }

    public String getCreatorEmail() { return creatorEmail; }
    public void setCreatorEmail(String creatorEmail) { this.creatorEmail = creatorEmail; }
}
