package com.teradata.resourcemanagement.model;

import java.sql.Timestamp;
import java.time.LocalDate;

/**
 * Model class untuk Work Log
 */
public class WorkLog {
    private int logId;
    private int userId;
    private Integer projectId;
    private LocalDate logDate;
    private double hoursWorked;
    private String taskDescription;
    private String status; // "pending", "approved", "rejected"
    private Timestamp createdAt;
    
    // Additional fields untuk join queries
    private String employeeName;
    private String projectName;
    
    // Constructors
    public WorkLog() {}
    
    public WorkLog(int userId, Integer projectId, LocalDate logDate, 
                   double hoursWorked, String taskDescription) {
        this.userId = userId;
        this.projectId = projectId;
        this.logDate = logDate;
        this.hoursWorked = hoursWorked;
        this.taskDescription = taskDescription;
        this.status = "pending";
    }
    
    // Getters and Setters
    public int getLogId() { return logId; }
    public void setLogId(int logId) { this.logId = logId; }
    
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    
    public Integer getProjectId() { return projectId; }
    public void setProjectId(Integer projectId) { this.projectId = projectId; }
    
    public LocalDate getLogDate() { return logDate; }
    public void setLogDate(LocalDate logDate) { this.logDate = logDate; }
    
    public double getHoursWorked() { return hoursWorked; }
    public void setHoursWorked(double hoursWorked) { this.hoursWorked = hoursWorked; }
    
    public String getTaskDescription() { return taskDescription; }
    public void setTaskDescription(String taskDescription) { this.taskDescription = taskDescription; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    
    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
    
    public String getEmployeeName() { return employeeName; }
    public void setEmployeeName(String employeeName) { this.employeeName = employeeName; }
    
    public String getProjectName() { return projectName; }
    public void setProjectName(String projectName) { this.projectName = projectName; }
}
