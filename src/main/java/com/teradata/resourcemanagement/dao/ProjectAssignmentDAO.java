package com.teradata.resourcemanagement.dao;

import com.teradata.resourcemanagement.database.DatabaseConnection;
import com.teradata.resourcemanagement.model.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * ProjectAssignmentDAO - Data Access Object untuk Project Assignment
 */
public class ProjectAssignmentDAO {
    private Connection connection;
    
    public ProjectAssignmentDAO() {
        this.connection = DatabaseConnection.getInstance().getConnection();
    }
    
    public List<ProjectAssignment> getAllAssignments() throws SQLException {
        List<ProjectAssignment> assignments = new ArrayList<>();
        String sql = """
            SELECT pa.*, p.project_name, u.full_name as employee_name
            FROM project_assignments pa
            JOIN projects p ON pa.project_id = p.project_id
            JOIN users u ON pa.user_id = u.user_id
            ORDER BY pa.created_at DESC
        """;
        
        try (PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                assignments.add(mapResultSetToAssignment(rs));
            }
        }
        return assignments;
    }
    
    public List<ProjectAssignment> getAssignmentsByUserId(int userId) throws SQLException {
        List<ProjectAssignment> assignments = new ArrayList<>();
        String sql = """
            SELECT pa.*, p.project_name, u.full_name as employee_name
            FROM project_assignments pa
            JOIN projects p ON pa.project_id = p.project_id
            JOIN users u ON pa.user_id = u.user_id
            WHERE pa.user_id = ?
            ORDER BY pa.created_at DESC
        """;
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    assignments.add(mapResultSetToAssignment(rs));
                }
            }
        }
        return assignments;
    }
    
    public boolean insertAssignment(ProjectAssignment assignment) throws SQLException {
        String sql = "INSERT INTO project_assignments (project_id, user_id, assigned_date, role_in_project, allocation_percentage, assigned_by) VALUES (?, ?, ?, ?, ?, ?)";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, assignment.getProjectId());
            stmt.setInt(2, assignment.getUserId());
            stmt.setDate(3, Date.valueOf(assignment.getAssignedDate()));
            stmt.setString(4, assignment.getRoleInProject());
            stmt.setDouble(5, assignment.getAllocationPercentage());
            stmt.setInt(6, assignment.getAssignedBy());
            
            return stmt.executeUpdate() > 0;
        }
    }
    
    public boolean updateAssignmentStatus(int assignmentId, String status) throws SQLException {
        String sql = "UPDATE project_assignments SET status = ? WHERE assignment_id = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, status);
            stmt.setInt(2, assignmentId);
            
            return stmt.executeUpdate() > 0;
        }
    }
    
    private ProjectAssignment mapResultSetToAssignment(ResultSet rs) throws SQLException {
        ProjectAssignment assignment = new ProjectAssignment();
        assignment.setAssignmentId(rs.getInt("assignment_id"));
        assignment.setProjectId(rs.getInt("project_id"));
        assignment.setUserId(rs.getInt("user_id"));
        assignment.setAssignedDate(rs.getDate("assigned_date").toLocalDate());
        assignment.setRoleInProject(rs.getString("role_in_project"));
        assignment.setAllocationPercentage(rs.getDouble("allocation_percentage"));
        assignment.setStatus(rs.getString("status"));
        assignment.setAssignedBy(rs.getInt("assigned_by"));
        assignment.setCreatedAt(rs.getTimestamp("created_at"));
        assignment.setProjectName(rs.getString("project_name"));
        assignment.setEmployeeName(rs.getString("employee_name"));
        return assignment;
    }
}
