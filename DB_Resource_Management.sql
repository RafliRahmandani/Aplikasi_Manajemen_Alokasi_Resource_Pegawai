-- Database Schema untuk Sistem Manajemen Alokasi Resource Pegawai PT Teradata

CREATE DATABASE pt_teradata_resource_management;
USE pt_teradata_resource_management;

-- Tabel Users (Admin dan Pegawai)
CREATE TABLE users (
    user_id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    phone VARCHAR(20),
    role ENUM('admin', 'employee') NOT NULL,
    department VARCHAR(50),
    skills TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    is_active BOOLEAN DEFAULT TRUE
);

-- Tabel Projects
CREATE TABLE projects (
    project_id INT PRIMARY KEY AUTO_INCREMENT,
    project_name VARCHAR(100) NOT NULL,
    description TEXT,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    status ENUM('planning', 'active', 'completed', 'cancelled') DEFAULT 'planning',
    required_skills TEXT,
    priority ENUM('low', 'medium', 'high', 'critical') DEFAULT 'medium',
    created_by INT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (created_by) REFERENCES users(user_id)
);

-- Tabel Project Assignments
CREATE TABLE project_assignments (
    assignment_id INT PRIMARY KEY AUTO_INCREMENT,
    project_id INT NOT NULL,
    user_id INT NOT NULL,
    assigned_date DATE NOT NULL,
    role_in_project VARCHAR(50),
    allocation_percentage DECIMAL(5,2) DEFAULT 100.00,
    status ENUM('assigned', 'active', 'completed', 'removed') DEFAULT 'assigned',
    assigned_by INT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (project_id) REFERENCES projects(project_id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(user_id),
    FOREIGN KEY (assigned_by) REFERENCES users(user_id),
    UNIQUE KEY unique_assignment (project_id, user_id)
);

-- Tabel Employee Schedules
CREATE TABLE employee_schedules (
    schedule_id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL,
    schedule_date DATE NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    schedule_type ENUM('work', 'meeting', 'leave', 'training', 'project') DEFAULT 'work',
    description TEXT,
    project_id INT NULL,
    created_by INT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id),
    FOREIGN KEY (project_id) REFERENCES projects(project_id),
    FOREIGN KEY (created_by) REFERENCES users(user_id)
);

-- Tabel Work Logs
CREATE TABLE work_logs (
    log_id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL,
    project_id INT NULL,
    log_date DATE NOT NULL,
    hours_worked DECIMAL(4,2) NOT NULL,
    task_description TEXT,
    status ENUM('pending', 'approved', 'rejected') DEFAULT 'pending',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id),
    FOREIGN KEY (project_id) REFERENCES projects(project_id)
);

-- Tabel Notifications
CREATE TABLE notifications (
    notification_id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL,
    title VARCHAR(100) NOT NULL,
    message TEXT NOT NULL,
    type ENUM('schedule_conflict', 'project_assignment', 'deadline_reminder', 'general') DEFAULT 'general',
    is_read BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id)
);

-- Tabel Schedule Conflicts
CREATE TABLE schedule_conflicts (
    conflict_id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL,
    schedule1_id INT NOT NULL,
    schedule2_id INT NOT NULL,
    conflict_type ENUM('time_overlap', 'double_booking', 'overallocation') NOT NULL,
    status ENUM('unresolved', 'resolved', 'ignored') DEFAULT 'unresolved',
    resolved_by INT NULL,
    resolved_at TIMESTAMP NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id),
    FOREIGN KEY (schedule1_id) REFERENCES employee_schedules(schedule_id),
    FOREIGN KEY (schedule2_id) REFERENCES employee_schedules(schedule_id),
    FOREIGN KEY (resolved_by) REFERENCES users(user_id)
);

-- Insert data sample untuk testing
INSERT INTO users (username, password, full_name, email, phone, role, department, skills) VALUES
('admin', 'admin123', 'Administrator', 'admin@teradata.com', '021-1234567', 'admin', 'IT', 'System Administration, Project Management'),
('john.doe', 'password123', 'John Doe', 'john.doe@teradata.com', '021-1234568', 'employee', 'Development', 'Java, Spring Boot, MySQL, React'),
('jane.smith', 'password123', 'Jane Smith', 'jane.smith@teradata.com', '021-1234569', 'employee', 'Development', 'Python, Django, PostgreSQL, Vue.js'),
('mike.wilson', 'password123', 'Mike Wilson', 'mike.wilson@teradata.com', '021-1234570', 'employee', 'Testing', 'Manual Testing, Automation, Selenium, JUnit');

INSERT INTO projects (project_name, description, start_date, end_date, status, required_skills, priority, created_by) VALUES
('Data Analytics Platform', 'Membangun platform analytics untuk Big Data', '2025-08-20', '2025-12-31', 'planning', 'Java, Spring Boot, MySQL, React', 'high', 1),
('Mobile App Development', 'Pengembangan aplikasi mobile untuk customer', '2025-09-01', '2025-11-30', 'planning', 'React Native, Node.js, MongoDB', 'medium', 1),
('Quality Assurance System', 'Implementasi sistem QA otomatis', '2025-08-25', '2025-10-15', 'planning', 'Testing, Automation, Selenium', 'high', 1);

-- Indexes untuk optimasi performa
CREATE INDEX idx_user_role ON users(role);
CREATE INDEX idx_user_department ON users(department);
CREATE INDEX idx_project_status ON projects(status);
CREATE INDEX idx_project_dates ON projects(start_date, end_date);
CREATE INDEX idx_schedule_user_date ON employee_schedules(user_id, schedule_date);
CREATE INDEX idx_assignment_project ON project_assignments(project_id);
CREATE INDEX idx_assignment_user ON project_assignments(user_id);
CREATE INDEX idx_notifications_user ON notifications(user_id, is_read);
CREATE INDEX idx_worklog_user_date ON work_logs(user_id, log_date);