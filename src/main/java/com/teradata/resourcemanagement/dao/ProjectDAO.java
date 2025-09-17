package com.teradata.resourcemanagement.dao;

import com.teradata.resourcemanagement.database.DatabaseConnection;
import com.teradata.resourcemanagement.model.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * ProjectDAO - Data Access Object untuk Project
 */
public class ProjectDAO {
    private Connection connection;
    
    public ProjectDAO() {
        this.connection = DatabaseConnection.getInstance().getConnection();
    }
    
    public List<Project> getAllProjects() throws SQLException {
        List<Project> projects = new ArrayList<>();
        String sql = "SELECT * FROM projects ORDER BY created_at DESC";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                projects.add(mapResultSetToProject(rs));
            }
        }
        return projects;
    }
    
    public boolean insertProject(Project project) throws SQLException {
        String sql = "INSERT INTO projects (project_name, description, start_date, end_date, required_skills, priority, created_by) VALUES (?, ?, ?, ?, ?, ?, ?)";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, project.getProjectName());
            stmt.setString(2, project.getDescription());
            stmt.setDate(3, Date.valueOf(project.getStartDate()));
            stmt.setDate(4, Date.valueOf(project.getEndDate()));
            stmt.setString(5, project.getRequiredSkills());
            stmt.setString(6, project.getPriority());
            stmt.setInt(7, project.getCreatedBy());
            
            return stmt.executeUpdate() > 0;
        }
    }
    
    public boolean updateProject(Project project) throws SQLException {
        String sql = "UPDATE projects SET project_name = ?, description = ?, start_date = ?, end_date = ?, status = ?, required_skills = ?, priority = ? WHERE project_id = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, project.getProjectName());
            stmt.setString(2, project.getDescription());
            stmt.setDate(3, Date.valueOf(project.getStartDate()));
            stmt.setDate(4, Date.valueOf(project.getEndDate()));
            stmt.setString(5, project.getStatus());
            stmt.setString(6, project.getRequiredSkills());
            stmt.setString(7, project.getPriority());
            stmt.setInt(8, project.getProjectId());
            
            return stmt.executeUpdate() > 0;
        }
    }
    
    public boolean deleteProject(int projectId) throws SQLException {
        String sql = "DELETE FROM projects WHERE project_id = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, projectId);
            return stmt.executeUpdate() > 0;
        }
    }
    
    public Project getProjectById(int projectId) throws SQLException {
        String sql = "SELECT * FROM projects WHERE project_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, projectId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToProject(rs);
                }
            }
        }
        return null;
    }
    
    private Project mapResultSetToProject(ResultSet rs) throws SQLException {
        Project project = new Project();
        project.setProjectId(rs.getInt("project_id"));
        project.setProjectName(rs.getString("project_name"));
        project.setDescription(rs.getString("description"));
        project.setStartDate(rs.getDate("start_date").toLocalDate());
        project.setEndDate(rs.getDate("end_date").toLocalDate());
        project.setStatus(rs.getString("status"));
        project.setRequiredSkills(rs.getString("required_skills"));
        project.setPriority(rs.getString("priority"));
        project.setCreatedBy(rs.getInt("created_by"));
        project.setCreatedAt(rs.getTimestamp("created_at"));
        project.setUpdatedAt(rs.getTimestamp("updated_at"));
        return project;
    }
}
