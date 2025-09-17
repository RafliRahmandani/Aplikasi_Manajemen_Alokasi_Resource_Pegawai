package com.teradata.resourcemanagement.model;

import java.sql.Timestamp;

/**
 * Model class untuk Schedule Conflict
 */
public class ScheduleConflict {
    private int conflictId;
    private int userId;
    private int schedule1Id;
    private int schedule2Id;
    private String conflictType; // "time_overlap", "double_booking", "overallocation"
    private String status; // "unresolved", "resolved", "ignored"
    private Integer resolvedBy;
    private Timestamp resolvedAt;
    private Timestamp createdAt;
    
    // Additional fields untuk join queries
    private String employeeName;
    private String schedule1Description;
    private String schedule2Description;
    
    // Constructors
    public ScheduleConflict() {}
    
    public ScheduleConflict(int userId, int schedule1Id, int schedule2Id, String conflictType) {
        this.userId = userId;
        this.schedule1Id = schedule1Id;
        this.schedule2Id = schedule2Id;
        this.conflictType = conflictType;
        this.status = "unresolved";
    }
    
    // Getters and Setters
    public int getConflictId() { return conflictId; }
    public void setConflictId(int conflictId) { this.conflictId = conflictId; }
    
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    
    public int getSchedule1Id() { return schedule1Id; }
    public void setSchedule1Id(int schedule1Id) { this.schedule1Id = schedule1Id; }
    
    public int getSchedule2Id() { return schedule2Id; }
    public void setSchedule2Id(int schedule2Id) { this.schedule2Id = schedule2Id; }
    
    public String getConflictType() { return conflictType; }
    public void setConflictType(String conflictType) { this.conflictType = conflictType; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    
    public Integer getResolvedBy() { return resolvedBy; }
    public void setResolvedBy(Integer resolvedBy) { this.resolvedBy = resolvedBy; }
    
    public Timestamp getResolvedAt() { return resolvedAt; }
    public void setResolvedAt(Timestamp resolvedAt) { this.resolvedAt = resolvedAt; }
    
    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
    
    public String getEmployeeName() { return employeeName; }
    public void setEmployeeName(String employeeName) { this.employeeName = employeeName; }
    
    public String getSchedule1Description() { return schedule1Description; }
    public void setSchedule1Description(String schedule1Description) { this.schedule1Description = schedule1Description; }
    
    public String getSchedule2Description() { return schedule2Description; }
    public void setSchedule2Description(String schedule2Description) { this.schedule2Description = schedule2Description; }
}
