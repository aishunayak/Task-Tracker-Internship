package com.smarttasktracker.model;

import java.sql.Timestamp;
import java.util.List;
import java.util.ArrayList;

public class Issue {
    private int id;
    private String issueName;
    private Integer taskId;
    private String taskTitle;
    private String department;
    private String priority;
    private String status;
    private String description;
    private String assignmentType;  // NEW
    private Integer assignedTo;
    private Integer createdBy;
    private Timestamp createdAt;
    private Timestamp updatedAt;
    private Timestamp startDate;
    private boolean isDeleted;

    private String creatorName;
    private String creatorEmail;

    private List<User> assignedMembers;
    private String assignedMembersNames;

    public Issue() {
        this.assignedMembers = new ArrayList<>();
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getIssueName() { return issueName; }
    public void setIssueName(String issueName) { this.issueName = issueName; }

    public Integer getTaskId() { return taskId; }
    public void setTaskId(Integer taskId) { this.taskId = taskId; }

    public String getTaskTitle() { return taskTitle; }
    public void setTaskTitle(String taskTitle) { this.taskTitle = taskTitle; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getAssignmentType() { return assignmentType; }
    public void setAssignmentType(String assignmentType) { this.assignmentType = assignmentType; }

    public Integer getAssignedTo() { return assignedTo; }
    public void setAssignedTo(Integer assignedTo) { this.assignedTo = assignedTo; }

    public Integer getCreatedBy() { return createdBy; }
    public void setCreatedBy(Integer createdBy) { this.createdBy = createdBy; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public Timestamp getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Timestamp updatedAt) { this.updatedAt = updatedAt; }

    public Timestamp getStartDate() { return startDate; }
    public void setStartDate(Timestamp startDate) { this.startDate = startDate; }

    public boolean isDeleted() { return isDeleted; }
    public void setDeleted(boolean deleted) { isDeleted = deleted; }

    public String getCreatorName() { return creatorName; }
    public void setCreatorName(String creatorName) { this.creatorName = creatorName; }

    public String getCreatorEmail() { return creatorEmail; }
    public void setCreatorEmail(String creatorEmail) { this.creatorEmail = creatorEmail; }

    public List<User> getAssignedMembers() { return assignedMembers; }
    public void setAssignedMembers(List<User> assignedMembers) { this.assignedMembers = assignedMembers; }

    public String getAssignedMembersNames() { return assignedMembersNames; }
    public void setAssignedMembersNames(String assignedMembersNames) { this.assignedMembersNames = assignedMembersNames; }
}
