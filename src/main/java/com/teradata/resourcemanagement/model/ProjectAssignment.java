package com.teradata.resourcemanagement.model;

import java.sql.Timestamp;
import java.time.LocalDate;

/**
 * Model class untuk Project Assignment
 */
public class ProjectAssignment {
    private int assignmentId;
    private int projectId;
    private int userId;
    private LocalDate assignedDate;
    private String roleInProject;
    private double allocationPercentage;
    private String status; // "assigned", "active", "completed", "removed"
    private int assignedBy;
    private Timestamp createdAt;
    
    // Additional fields untuk join queries
    private String projectName;
    private String employeeName;
    
    // Constructors
    public ProjectAssignment() {}
    
    public ProjectAssignment(int projectId, int userId, LocalDate assignedDate, 
                           String roleInProject, double allocationPercentage, int assignedBy) {
        this.projectId = projectId;
        this.userId = userId;
        this.assignedDate = assignedDate;
        this.roleInProject = roleInProject;
        this.allocationPercentage = allocationPercentage;
        this.assignedBy = assignedBy;
        this.status = "assigned";
    }
    
    // Getters and Setters
    public int getAssignmentId() { return assignmentId; }
    public void setAssignmentId(int assignmentId) { this.assignmentId = assignmentId; }
    
    public int getProjectId() { return projectId; }
    public void setProjectId(int projectId) { this.projectId = projectId; }
    
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    
    public LocalDate getAssignedDate() { return assignedDate; }
    public void setAssignedDate(LocalDate assignedDate) { this.assignedDate = assignedDate; }
    
    public String getRoleInProject() { return roleInProject; }
    public void setRoleInProject(String roleInProject) { this.roleInProject = roleInProject; }
    
    public double getAllocationPercentage() { return allocationPercentage; }
    public void setAllocationPercentage(double allocationPercentage) { this.allocationPercentage = allocationPercentage; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    
    public int getAssignedBy() { return assignedBy; }
    public void setAssignedBy(int assignedBy) { this.assignedBy = assignedBy; }
    
    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
    
    public String getProjectName() { return projectName; }
    public void setProjectName(String projectName) { this.projectName = projectName; }
    
    public String getEmployeeName() { return employeeName; }
    public void setEmployeeName(String employeeName) { this.employeeName = employeeName; }
}
