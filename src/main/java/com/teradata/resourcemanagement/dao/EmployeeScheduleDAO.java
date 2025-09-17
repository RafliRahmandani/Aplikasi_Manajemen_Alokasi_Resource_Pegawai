package com.teradata.resourcemanagement.dao;

import com.teradata.resourcemanagement.database.DatabaseConnection;
import com.teradata.resourcemanagement.model.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * EmployeeScheduleDAO - Data Access Object untuk Employee Schedule
 */
public class EmployeeScheduleDAO {
    private Connection connection;
    
    public EmployeeScheduleDAO() {
        this.connection = DatabaseConnection.getInstance().getConnection();
    }
    
    public List<EmployeeSchedule> getAllSchedules() throws SQLException {
        List<EmployeeSchedule> schedules = new ArrayList<>();
        String sql = """
            SELECT es.*, u.full_name as employee_name, p.project_name
            FROM employee_schedules es
            JOIN users u ON es.user_id = u.user_id
            LEFT JOIN projects p ON es.project_id = p.project_id
            ORDER BY es.schedule_date DESC, es.start_time ASC
        """;
        
        try (PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                schedules.add(mapResultSetToSchedule(rs));
            }
        }
        return schedules;
    }
    
    public List<EmployeeSchedule> getSchedulesByUserId(int userId) throws SQLException {
        List<EmployeeSchedule> schedules = new ArrayList<>();
        String sql = """
            SELECT es.*, u.full_name as employee_name, p.project_name
            FROM employee_schedules es
            JOIN users u ON es.user_id = u.user_id
            LEFT JOIN projects p ON es.project_id = p.project_id
            WHERE es.user_id = ?
            ORDER BY es.schedule_date DESC, es.start_time ASC
        """;
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    schedules.add(mapResultSetToSchedule(rs));
                }
            }
        }
        return schedules;
    }
    
    public boolean insertSchedule(EmployeeSchedule schedule) throws SQLException {
        String sql = "INSERT INTO employee_schedules (user_id, schedule_date, start_time, end_time, schedule_type, description, project_id, created_by) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, schedule.getUserId());
            stmt.setDate(2, Date.valueOf(schedule.getScheduleDate()));
            stmt.setTime(3, Time.valueOf(schedule.getStartTime()));
            stmt.setTime(4, Time.valueOf(schedule.getEndTime()));
            stmt.setString(5, schedule.getScheduleType());
            stmt.setString(6, schedule.getDescription());
            if (schedule.getProjectId() != null) {
                stmt.setInt(7, schedule.getProjectId());
            } else {
                stmt.setNull(7, Types.INTEGER);
            }
            stmt.setInt(8, schedule.getCreatedBy());
            
            return stmt.executeUpdate() > 0;
        }
    }
    
    public boolean updateSchedule(EmployeeSchedule schedule) throws SQLException {
        String sql = "UPDATE employee_schedules SET schedule_date = ?, start_time = ?, end_time = ?, schedule_type = ?, description = ?, project_id = ? WHERE schedule_id = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setDate(1, Date.valueOf(schedule.getScheduleDate()));
            stmt.setTime(2, Time.valueOf(schedule.getStartTime()));
            stmt.setTime(3, Time.valueOf(schedule.getEndTime()));
            stmt.setString(4, schedule.getScheduleType());
            stmt.setString(5, schedule.getDescription());
            if (schedule.getProjectId() != null) {
                stmt.setInt(6, schedule.getProjectId());
            } else {
                stmt.setNull(6, Types.INTEGER);
            }
            stmt.setInt(7, schedule.getScheduleId());
            
            return stmt.executeUpdate() > 0;
        }
    }
    
    public boolean deleteSchedule(int scheduleId) throws SQLException {
        String sql = "DELETE FROM employee_schedules WHERE schedule_id = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, scheduleId);
            return stmt.executeUpdate() > 0;
        }
    }
    
    // Method untuk deteksi konflik jadwal
    public List<EmployeeSchedule> findConflictingSchedules(int userId, LocalDate date, LocalTime startTime, LocalTime endTime, int excludeScheduleId) throws SQLException {
        List<EmployeeSchedule> conflicts = new ArrayList<>();
        String sql = """
            SELECT es.*, u.full_name as employee_name, p.project_name
            FROM employee_schedules es
            JOIN users u ON es.user_id = u.user_id
            LEFT JOIN projects p ON es.project_id = p.project_id
            WHERE es.user_id = ? AND es.schedule_date = ? 
            AND es.schedule_id != ?
            AND ((es.start_time <= ? AND es.end_time > ?) 
                OR (es.start_time < ? AND es.end_time >= ?)
                OR (es.start_time >= ? AND es.end_time <= ?))
        """;
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.setDate(2, Date.valueOf(date));
            stmt.setInt(3, excludeScheduleId);
            stmt.setTime(4, Time.valueOf(startTime));
            stmt.setTime(5, Time.valueOf(startTime));
            stmt.setTime(6, Time.valueOf(endTime));
            stmt.setTime(7, Time.valueOf(endTime));
            stmt.setTime(8, Time.valueOf(startTime));
            stmt.setTime(9, Time.valueOf(endTime));
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    conflicts.add(mapResultSetToSchedule(rs));
                }
            }
        }
        return conflicts;
    }
    
    private EmployeeSchedule mapResultSetToSchedule(ResultSet rs) throws SQLException {
        EmployeeSchedule schedule = new EmployeeSchedule();
        schedule.setScheduleId(rs.getInt("schedule_id"));
        schedule.setUserId(rs.getInt("user_id"));
        schedule.setScheduleDate(rs.getDate("schedule_date").toLocalDate());
        schedule.setStartTime(rs.getTime("start_time").toLocalTime());
        schedule.setEndTime(rs.getTime("end_time").toLocalTime());
        schedule.setScheduleType(rs.getString("schedule_type"));
        schedule.setDescription(rs.getString("description"));
        
        int projectId = rs.getInt("project_id");
        if (!rs.wasNull()) {
            schedule.setProjectId(projectId);
        }
        
        schedule.setCreatedBy(rs.getInt("created_by"));
        schedule.setCreatedAt(rs.getTimestamp("created_at"));
        schedule.setUpdatedAt(rs.getTimestamp("updated_at"));
        schedule.setEmployeeName(rs.getString("employee_name"));
        schedule.setProjectName(rs.getString("project_name"));
        
        return schedule;
    }
}
