package com.teradata.resourcemanagement.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

import com.teradata.resourcemanagement.dao.EmployeeScheduleDAO;
import com.teradata.resourcemanagement.dao.NotificationDAO;
import com.teradata.resourcemanagement.dao.ProjectAssignmentDAO;
import com.teradata.resourcemanagement.dao.ProjectDAO;
import com.teradata.resourcemanagement.dao.UserDAO;
import com.teradata.resourcemanagement.model.EmployeeSchedule;
import com.teradata.resourcemanagement.model.Notification;
import com.teradata.resourcemanagement.model.Project;
import com.teradata.resourcemanagement.model.ProjectAssignment;
import com.teradata.resourcemanagement.model.User;

/**
 * Admin Main Frame - Interface utama untuk Administrator
 */
public class AdminMainFrame extends JFrame {
    private User currentUser;
    private JTabbedPane tabbedPane;
    
    // DAOs
    private UserDAO userDAO;
    private ProjectDAO projectDAO;
    private ProjectAssignmentDAO assignmentDAO;
    private EmployeeScheduleDAO scheduleDAO;
    private NotificationDAO notificationDAO;
    
    // Components for different tabs
    private JTable projectTable, employeeTable, scheduleTable, assignmentTable;
    private DefaultTableModel projectTableModel, employeeTableModel, scheduleTableModel, assignmentTableModel;
    
    public AdminMainFrame(User user) {
        this.currentUser = user;
        initializeDAOs();
        initializeComponents();
        setupLayout();
        setupEventHandlers();
        loadData();
        
        setTitle("PT Teradata - Admin Dashboard (" + user.getFullName() + ")");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setLocationRelativeTo(null);
    }
    
    private void initializeDAOs() {
        userDAO = new UserDAO();
        projectDAO = new ProjectDAO();
        assignmentDAO = new ProjectAssignmentDAO();
        scheduleDAO = new EmployeeScheduleDAO();
        notificationDAO = new NotificationDAO();
    }
    
    private void initializeComponents() {
        tabbedPane = new JTabbedPane();
        
        // Initialize table models
        projectTableModel = new DefaultTableModel(
            new String[]{"ID", "Nama Proyek", "Status", "Tanggal Mulai", "Tanggal Selesai", "Prioritas"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        
        employeeTableModel = new DefaultTableModel(
            new String[]{"ID", "Nama Lengkap", "Username", "Email", "Department", "Skills"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        
        scheduleTableModel = new DefaultTableModel(
            new String[]{"ID", "Pegawai", "Tanggal", "Waktu Mulai", "Waktu Selesai", "Tipe", "Deskripsi", "Proyek"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        
        assignmentTableModel = new DefaultTableModel(
            new String[]{"ID", "Proyek", "Pegawai", "Role", "Alokasi %", "Status", "Tanggal Assigned"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        
        // Initialize tables
        projectTable = new JTable(projectTableModel);
        employeeTable = new JTable(employeeTableModel);
        scheduleTable = new JTable(scheduleTableModel);
        assignmentTable = new JTable(assignmentTableModel);
        
        // Set table properties
        setupTable(projectTable);
        setupTable(employeeTable);
        setupTable(scheduleTable);
        setupTable(assignmentTable);
    }
    
    private void setupTable(JTable table) {
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(25);
        table.getTableHeader().setBackground(new Color(0, 102, 204));
        table.getTableHeader().setForeground(Color.WHITE);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
    }
    
    private void setupLayout() {
        setLayout(new BorderLayout());
        
        // Header Panel
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(0, 102, 204));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        
        JLabel titleLabel = new JLabel("Admin Dashboard - " + currentUser.getFullName());
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titleLabel.setForeground(Color.WHITE);
        
        JButton logoutButton = new JButton("Logout");
        logoutButton.setBackground(Color.WHITE);
        logoutButton.setForeground(new Color(0, 102, 204));
        logoutButton.addActionListener(e -> logout());
        
        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(logoutButton, BorderLayout.EAST);
        
        // Create tabs
        createProjectManagementTab();
        createEmployeeManagementTab();
        createScheduleManagementTab();
        createAssignmentManagementTab();
        createReportsTab();
        
        add(headerPanel, BorderLayout.NORTH);
        add(tabbedPane, BorderLayout.CENTER);
    }
    
    private void createProjectManagementTab() {
        JPanel projectPanel = new JPanel(new BorderLayout());
        
        // Buttons Panel
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton addProjectButton = new JButton("Tambah Proyek");
        JButton editProjectButton = new JButton("Edit Proyek");
        JButton deleteProjectButton = new JButton("Hapus Proyek");
        JButton refreshProjectButton = new JButton("Refresh");
        
        buttonPanel.add(addProjectButton);
        buttonPanel.add(editProjectButton);
        buttonPanel.add(deleteProjectButton);
        buttonPanel.add(refreshProjectButton);
        
        // Add event handlers
        addProjectButton.addActionListener(e -> showAddProjectDialog());
        editProjectButton.addActionListener(e -> showEditProjectDialog());
        deleteProjectButton.addActionListener(e -> deleteSelectedProject());
        refreshProjectButton.addActionListener(e -> loadProjectData());
        
        projectPanel.add(buttonPanel, BorderLayout.NORTH);
        projectPanel.add(new JScrollPane(projectTable), BorderLayout.CENTER);
        
        tabbedPane.addTab("Manajemen Proyek", projectPanel);
    }
    
    private void createEmployeeManagementTab() {
        JPanel employeePanel = new JPanel(new BorderLayout());
        
        // Buttons Panel
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton refreshEmployeeButton = new JButton("Refresh");
        JButton viewEmployeeButton = new JButton("Lihat Detail");
        
        buttonPanel.add(refreshEmployeeButton);
        buttonPanel.add(viewEmployeeButton);
        
        refreshEmployeeButton.addActionListener(e -> loadEmployeeData());
        viewEmployeeButton.addActionListener(e -> showEmployeeDetail());
        
        employeePanel.add(buttonPanel, BorderLayout.NORTH);
        employeePanel.add(new JScrollPane(employeeTable), BorderLayout.CENTER);
        
        tabbedPane.addTab("Data Pegawai", employeePanel);
    }
    
    private void createScheduleManagementTab() {
        JPanel schedulePanel = new JPanel(new BorderLayout());
        
        // Buttons Panel
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton addScheduleButton = new JButton("Tambah Jadwal");
        JButton editScheduleButton = new JButton("Edit Jadwal");
        JButton deleteScheduleButton = new JButton("Hapus Jadwal");
        JButton refreshScheduleButton = new JButton("Refresh");
        JButton checkConflictsButton = new JButton("Cek Konflik");
        
        buttonPanel.add(addScheduleButton);
        buttonPanel.add(editScheduleButton);
        buttonPanel.add(deleteScheduleButton);
        buttonPanel.add(refreshScheduleButton);
        buttonPanel.add(checkConflictsButton);
        
        addScheduleButton.addActionListener(e -> showAddScheduleDialog());
        editScheduleButton.addActionListener(e -> showEditScheduleDialog());
        deleteScheduleButton.addActionListener(e -> deleteSelectedSchedule());
        refreshScheduleButton.addActionListener(e -> loadScheduleData());
        checkConflictsButton.addActionListener(e -> checkScheduleConflicts());
        
        schedulePanel.add(buttonPanel, BorderLayout.NORTH);
        schedulePanel.add(new JScrollPane(scheduleTable), BorderLayout.CENTER);
        
        tabbedPane.addTab("Manajemen Jadwal", schedulePanel);
    }
    
    private void createAssignmentManagementTab() {
        JPanel assignmentPanel = new JPanel(new BorderLayout());
        
        // Buttons Panel
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton assignEmployeeButton = new JButton("Assign Pegawai");
        JButton updateStatusButton = new JButton("Update Status");
        JButton refreshAssignmentButton = new JButton("Refresh");
        
        buttonPanel.add(assignEmployeeButton);
        buttonPanel.add(updateStatusButton);
        buttonPanel.add(refreshAssignmentButton);
        
        assignEmployeeButton.addActionListener(e -> showAssignEmployeeDialog());
        updateStatusButton.addActionListener(e -> updateAssignmentStatus());
        refreshAssignmentButton.addActionListener(e -> loadAssignmentData());
        
        assignmentPanel.add(buttonPanel, BorderLayout.NORTH);
        assignmentPanel.add(new JScrollPane(assignmentTable), BorderLayout.CENTER);
        
        tabbedPane.addTab("Penugasan Proyek", assignmentPanel);
    }
    
    private void createReportsTab() {
        JPanel reportsPanel = new JPanel(new BorderLayout());
        
        JTextArea reportArea = new JTextArea();
        reportArea.setEditable(false);
        reportArea.setFont(new Font("Courier New", Font.PLAIN, 12));
        
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton generateReportButton = new JButton("Generate Laporan");
        
        generateReportButton.addActionListener(e -> generateReport(reportArea));
        buttonPanel.add(generateReportButton);
        
        reportsPanel.add(buttonPanel, BorderLayout.NORTH);
        reportsPanel.add(new JScrollPane(reportArea), BorderLayout.CENTER);
        
        tabbedPane.addTab("Laporan", reportsPanel);
    }
    
    private void setupEventHandlers() {
        // Additional event handlers can be added here
    }
    
    private void loadData() {
        loadProjectData();
        loadEmployeeData();
        loadScheduleData();
        loadAssignmentData();
    }
    
    private void loadProjectData() {
        try {
            List<Project> projects = projectDAO.getAllProjects();
            projectTableModel.setRowCount(0);
            
            for (Project project : projects) {
                projectTableModel.addRow(new Object[]{
                    project.getProjectId(),
                    project.getProjectName(),
                    project.getStatus(),
                    project.getStartDate(),
                    project.getEndDate(),
                    project.getPriority()
                });
            }
        } catch (SQLException e) {
            showErrorDialog("Error loading project data: " + e.getMessage());
        }
    }
    
    private void loadEmployeeData() {
        try {
            List<User> employees = userDAO.getEmployees();
            employeeTableModel.setRowCount(0);
            
            for (User employee : employees) {
                employeeTableModel.addRow(new Object[]{
                    employee.getUserId(),
                    employee.getFullName(),
                    employee.getUsername(),
                    employee.getEmail(),
                    employee.getDepartment(),
                    employee.getSkills()
                });
            }
        } catch (SQLException e) {
            showErrorDialog("Error loading employee data: " + e.getMessage());
        }
    }
    
    private void loadScheduleData() {
        try {
            List<EmployeeSchedule> schedules = scheduleDAO.getAllSchedules();
            scheduleTableModel.setRowCount(0);
            
            for (EmployeeSchedule schedule : schedules) {
                scheduleTableModel.addRow(new Object[]{
                    schedule.getScheduleId(),
                    schedule.getEmployeeName(),
                    schedule.getScheduleDate(),
                    schedule.getStartTime(),
                    schedule.getEndTime(),
                    schedule.getScheduleType(),
                    schedule.getDescription(),
                    schedule.getProjectName() != null ? schedule.getProjectName() : "-"
                });
            }
        } catch (SQLException e) {
            showErrorDialog("Error loading schedule data: " + e.getMessage());
        }
    }
    
    private void loadAssignmentData() {
        try {
            List<ProjectAssignment> assignments = assignmentDAO.getAllAssignments();
            assignmentTableModel.setRowCount(0);
            
            for (ProjectAssignment assignment : assignments) {
                assignmentTableModel.addRow(new Object[]{
                    assignment.getAssignmentId(),
                    assignment.getProjectName(),
                    assignment.getEmployeeName(),
                    assignment.getRoleInProject(),
                    assignment.getAllocationPercentage() + "%",
                    assignment.getStatus(),
                    assignment.getAssignedDate()
                });
            }
        } catch (SQLException e) {
            showErrorDialog("Error loading assignment data: " + e.getMessage());
        }
    }
    
    // Dialog methods
    private void showAddProjectDialog() {
        JDialog dialog = new JDialog(this, "Tambah Proyek Baru", true);
        dialog.setSize(400, 350);
        dialog.setLocationRelativeTo(this);
        
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;

        JTextField nameField = new JTextField(20);
        JTextArea descArea = new JTextArea(4, 20);
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);
        JScrollPane descScroll = new JScrollPane(descArea);
        descScroll.setPreferredSize(descArea.getPreferredSize());

        JTextField startDateField = new JTextField("2025-08-20", 20);
        JTextField endDateField = new JTextField("2025-12-31", 20);
        JComboBox<String> priorityCombo = new JComboBox<>(new String[]{"low", "medium", "high", "critical"});
        JTextField skillsField = new JTextField(20);

        // Nama Proyek
        gbc.gridx = 0; gbc.gridy = 0; gbc.anchor = GridBagConstraints.WEST;
        panel.add(new JLabel("Nama Proyek:"), gbc);
        gbc.gridx = 1; panel.add(nameField, gbc);

        // Deskripsi
        gbc.gridx = 0; gbc.gridy = 1; gbc.anchor = GridBagConstraints.NORTHWEST;
        panel.add(new JLabel("Deskripsi:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.BOTH; gbc.weighty = 0.2;
        panel.add(descScroll, gbc);
        gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weighty = 0;

        // Tanggal Mulai
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("Tanggal Mulai (YYYY-MM-DD):"), gbc);
        gbc.gridx = 1; panel.add(startDateField, gbc);

        // Tanggal Selesai
        gbc.gridx = 0; gbc.gridy = 3;
        panel.add(new JLabel("Tanggal Selesai (YYYY-MM-DD):"), gbc);
        gbc.gridx = 1; panel.add(endDateField, gbc);

        // Prioritas
        gbc.gridx = 0; gbc.gridy = 4;
        panel.add(new JLabel("Prioritas:"), gbc);
        gbc.gridx = 1; panel.add(priorityCombo, gbc);

        // Skills
        gbc.gridx = 0; gbc.gridy = 5;
        panel.add(new JLabel("Skills Diperlukan:"), gbc);
        gbc.gridx = 1; panel.add(skillsField, gbc);

        // Tombol
        JPanel buttonPanel = new JPanel();
        JButton saveButton = new JButton("Simpan");
        JButton cancelButton = new JButton("Batal");

        saveButton.addActionListener(e -> {
            try {
                Project project = new Project(
                    nameField.getText().trim(),
                    descArea.getText().trim(),
                    LocalDate.parse(startDateField.getText().trim()),
                    LocalDate.parse(endDateField.getText().trim()),
                    skillsField.getText().trim(),
                    priorityCombo.getSelectedItem().toString(),
                    currentUser.getUserId()
                );

                if (projectDAO.insertProject(project)) {
                    JOptionPane.showMessageDialog(dialog, "Proyek berhasil ditambahkan!");
                    dialog.dispose();
                    loadProjectData();
                } else {
                    JOptionPane.showMessageDialog(dialog, "Gagal menambahkan proyek!");
                }
            } catch (DateTimeParseException ex) {
                JOptionPane.showMessageDialog(dialog, "Format tanggal salah! Gunakan YYYY-MM-DD");
            } catch (SQLException ex) {
                showErrorDialog("Database error: " + ex.getMessage());
            }
        });

        cancelButton.addActionListener(e -> dialog.dispose());

        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);

        gbc.gridx = 0; gbc.gridy = 6; gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        panel.add(buttonPanel, gbc);

        dialog.add(panel);
        dialog.setVisible(true);
    }
    
    private void showAddScheduleDialog() {
        JDialog dialog = new JDialog(this, "Tambah Jadwal", true);
        dialog.setSize(400, 350);
        dialog.setLocationRelativeTo(this);
        
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        
        // Load employees for combobox
        JComboBox<User> employeeCombo = new JComboBox<>();
        try {
            List<User> employees = userDAO.getEmployees();
            for (User emp : employees) {
                employeeCombo.addItem(emp);
            }
        } catch (SQLException e) {
            showErrorDialog("Error loading employees: " + e.getMessage());
        }
        
        JTextField dateField = new JTextField("2025-08-20", 15);
        JTextField startTimeField = new JTextField("09:00", 15);
        JTextField endTimeField = new JTextField("17:00", 15);
        JComboBox<String> typeCombo = new JComboBox<>(new String[]{"work", "meeting", "leave", "training", "project"});
        JTextArea descArea = new JTextArea(3, 15);
        
        // Layout
        gbc.gridx = 0; gbc.gridy = 0; gbc.anchor = GridBagConstraints.WEST;
        panel.add(new JLabel("Pegawai:"), gbc);
        gbc.gridx = 1; panel.add(employeeCombo, gbc);
        
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Tanggal (YYYY-MM-DD):"), gbc);
        gbc.gridx = 1; panel.add(dateField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("Waktu Mulai (HH:MM):"), gbc);
        gbc.gridx = 1; panel.add(startTimeField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 3;
        panel.add(new JLabel("Waktu Selesai (HH:MM):"), gbc);
        gbc.gridx = 1; panel.add(endTimeField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 4;
        panel.add(new JLabel("Tipe:"), gbc);
        gbc.gridx = 1; panel.add(typeCombo, gbc);
        
        gbc.gridx = 0; gbc.gridy = 5;
        panel.add(new JLabel("Deskripsi:"), gbc);
        gbc.gridx = 1; panel.add(new JScrollPane(descArea), gbc);
        
        JPanel buttonPanel = new JPanel();
        JButton saveButton = new JButton("Simpan");
        JButton cancelButton = new JButton("Batal");
        
        saveButton.addActionListener(e -> {
            try {
                User selectedEmployee = (User) employeeCombo.getSelectedItem();
                if (selectedEmployee == null) {
                    JOptionPane.showMessageDialog(dialog, "Pilih pegawai terlebih dahulu!");
                    return;
                }
                
                LocalDate date = LocalDate.parse(dateField.getText().trim());
                LocalTime startTime = LocalTime.parse(startTimeField.getText().trim());
                LocalTime endTime = LocalTime.parse(endTimeField.getText().trim());
                
                // Check for conflicts
                List<EmployeeSchedule> conflicts = scheduleDAO.findConflictingSchedules(
                    selectedEmployee.getUserId(), date, startTime, endTime, 0
                );
                
                if (!conflicts.isEmpty()) {
                    int choice = JOptionPane.showConfirmDialog(dialog,
                        "Ditemukan konflik jadwal! Lanjutkan?",
                        "Konflik Jadwal", JOptionPane.YES_NO_OPTION);
                    if (choice != JOptionPane.YES_OPTION) {
                        return;
                    }
                }
                
                EmployeeSchedule schedule = new EmployeeSchedule(
                    selectedEmployee.getUserId(),
                    date, startTime, endTime,
                    typeCombo.getSelectedItem().toString(),
                    descArea.getText().trim(),
                    null, // project_id
                    currentUser.getUserId()
                );
                
                if (scheduleDAO.insertSchedule(schedule)) {
                    JOptionPane.showMessageDialog(dialog, "Jadwal berhasil ditambahkan!");
                    dialog.dispose();
                    loadScheduleData();
                } else {
                    JOptionPane.showMessageDialog(dialog, "Gagal menambahkan jadwal!");
                }
            } catch (DateTimeParseException ex) {
                JOptionPane.showMessageDialog(dialog, "Format tanggal/waktu salah!");
            } catch (SQLException ex) {
                showErrorDialog("Database error: " + ex.getMessage());
            }
        });
        
        cancelButton.addActionListener(e -> dialog.dispose());
        
        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);
        
        gbc.gridx = 0; gbc.gridy = 6; gbc.gridwidth = 2;
        panel.add(buttonPanel, gbc);
        
        dialog.add(panel);
        dialog.setVisible(true);
    }
    
    private void showAssignEmployeeDialog() {
        JDialog dialog = new JDialog(this, "Assign Pegawai ke Proyek", true);
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(this);
        
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        
        JComboBox<Project> projectCombo = new JComboBox<>();
        JComboBox<User> employeeCombo = new JComboBox<>();
        
        try {
            // Load projects
            List<Project> projects = projectDAO.getAllProjects();
            for (Project project : projects) {
                projectCombo.addItem(project);
            }
            
            // Load employees
            List<User> employees = userDAO.getEmployees();
            for (User employee : employees) {
                employeeCombo.addItem(employee);
            }
        } catch (SQLException e) {
            showErrorDialog("Error loading data: " + e.getMessage());
            return;
        }
        
        JTextField roleField = new JTextField("Developer", 15);
        JTextField allocationField = new JTextField("100", 15);
        
        // Layout
        gbc.gridx = 0; gbc.gridy = 0; gbc.anchor = GridBagConstraints.WEST;
        panel.add(new JLabel("Proyek:"), gbc);
        gbc.gridx = 1; panel.add(projectCombo, gbc);
        
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Pegawai:"), gbc);
        gbc.gridx = 1; panel.add(employeeCombo, gbc);
        
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("Role dalam Proyek:"), gbc);
        gbc.gridx = 1; panel.add(roleField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 3;
        panel.add(new JLabel("Alokasi (%):"), gbc);
        gbc.gridx = 1; panel.add(allocationField, gbc);
        
        JPanel buttonPanel = new JPanel();
        JButton assignButton = new JButton("Assign");
        JButton cancelButton = new JButton("Batal");
        
        assignButton.addActionListener(e -> {
            try {
                Project selectedProject = (Project) projectCombo.getSelectedItem();
                User selectedEmployee = (User) employeeCombo.getSelectedItem();
                
                if (selectedProject == null || selectedEmployee == null) {
                    JOptionPane.showMessageDialog(dialog, "Pilih proyek dan pegawai!");
                    return;
                }
                
                double allocation = Double.parseDouble(allocationField.getText().trim());
                
                ProjectAssignment assignment = new ProjectAssignment(
                    selectedProject.getProjectId(),
                    selectedEmployee.getUserId(),
                    LocalDate.now(),
                    roleField.getText().trim(),
                    allocation,
                    currentUser.getUserId()
                );
                
                if (assignmentDAO.insertAssignment(assignment)) {
                    // Send notification to employee
                    Notification notification = new Notification(
                        selectedEmployee.getUserId(),
                        "Penugasan Proyek Baru",
                        "Anda telah ditugaskan ke proyek: " + selectedProject.getProjectName(),
                        "project_assignment"
                    );
                    notificationDAO.insertNotification(notification);
                    
                    JOptionPane.showMessageDialog(dialog, "Pegawai berhasil di-assign!");
                    dialog.dispose();
                    loadAssignmentData();
                } else {
                    JOptionPane.showMessageDialog(dialog, "Gagal assign pegawai!");
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Alokasi harus berupa angka!");
            } catch (SQLException ex) {
                showErrorDialog("Database error: " + ex.getMessage());
            }
        });
        
        cancelButton.addActionListener(e -> dialog.dispose());
        
        buttonPanel.add(assignButton);
        buttonPanel.add(cancelButton);
        
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        panel.add(buttonPanel, gbc);
        
        dialog.add(panel);
        dialog.setVisible(true);
    }
    
    // Metode untuk mengedit, menghapus, dan operasi lainnya
    private void showEditProjectDialog() {
        int selectedRow = projectTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Pilih proyek yang akan diedit!");
            return;
        }
        
        int projectId = (Integer) projectTableModel.getValueAt(selectedRow, 0);
        try {
            Project project = projectDAO.getProjectById(projectId);
            if (project == null) {
                JOptionPane.showMessageDialog(this, "Proyek tidak ditemukan!");
                return;
            }
            
            JDialog dialog = new JDialog(this, "Edit Proyek", true);
            dialog.setSize(400, 350);
            dialog.setLocationRelativeTo(this);
            
            JPanel panel = new JPanel(new GridBagLayout());
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(5, 5, 5, 5);
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.weightx = 1;

            JTextField nameField = new JTextField(project.getProjectName(), 20);
            JTextArea descArea = new JTextArea(project.getDescription(), 4, 20);
            descArea.setLineWrap(true);
            descArea.setWrapStyleWord(true);
            JScrollPane descScroll = new JScrollPane(descArea);
            descScroll.setPreferredSize(descArea.getPreferredSize());

            JTextField startDateField = new JTextField(project.getStartDate().toString(), 20);
            JTextField endDateField = new JTextField(project.getEndDate().toString(), 20);
            JComboBox<String> priorityCombo = new JComboBox<>(new String[]{"low", "medium", "high", "critical"});
            priorityCombo.setSelectedItem(project.getPriority());
            JTextField skillsField = new JTextField(project.getRequiredSkills(), 20);

            // Nama Proyek
            gbc.gridx = 0; gbc.gridy = 0; gbc.anchor = GridBagConstraints.WEST;
            panel.add(new JLabel("Nama Proyek:"), gbc);
            gbc.gridx = 1; panel.add(nameField, gbc);

            // Deskripsi
            gbc.gridx = 0; gbc.gridy = 1; gbc.anchor = GridBagConstraints.NORTHWEST;
            panel.add(new JLabel("Deskripsi:"), gbc);
            gbc.gridx = 1; gbc.fill = GridBagConstraints.BOTH; gbc.weighty = 0.2;
            panel.add(descScroll, gbc);
            gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weighty = 0; // reset

            // Tanggal Mulai
            gbc.gridx = 0; gbc.gridy = 2;
            panel.add(new JLabel("Tanggal Mulai (YYYY-MM-DD):"), gbc);
            gbc.gridx = 1; panel.add(startDateField, gbc);

            // Tanggal Selesai
            gbc.gridx = 0; gbc.gridy = 3;
            panel.add(new JLabel("Tanggal Selesai (YYYY-MM-DD):"), gbc);
            gbc.gridx = 1; panel.add(endDateField, gbc);

            // Prioritas
            gbc.gridx = 0; gbc.gridy = 4;
            panel.add(new JLabel("Prioritas:"), gbc);
            gbc.gridx = 1; panel.add(priorityCombo, gbc);

            // Skills
            gbc.gridx = 0; gbc.gridy = 5;
            panel.add(new JLabel("Skills Diperlukan:"), gbc);
            gbc.gridx = 1; panel.add(skillsField, gbc);

            // Tombol
            JPanel buttonPanel = new JPanel();
            JButton saveButton = new JButton("Simpan");
            JButton cancelButton = new JButton("Batal");

            saveButton.addActionListener(e -> {
                try {
                    project.setProjectName(nameField.getText().trim());
                    project.setDescription(descArea.getText().trim());
                    project.setStartDate(LocalDate.parse(startDateField.getText().trim()));
                    project.setEndDate(LocalDate.parse(endDateField.getText().trim()));
                    project.setPriority(priorityCombo.getSelectedItem().toString());
                    project.setRequiredSkills(skillsField.getText().trim());

                    if (projectDAO.updateProject(project)) {
                        JOptionPane.showMessageDialog(dialog, "Proyek berhasil diperbarui!");
                        dialog.dispose();
                        loadProjectData();
                    } else {
                        JOptionPane.showMessageDialog(dialog, "Gagal memperbarui proyek!");
                    }
                } catch (DateTimeParseException ex) {
                    JOptionPane.showMessageDialog(dialog, "Format tanggal salah! Gunakan YYYY-MM-DD");
                } catch (SQLException ex) {
                    showErrorDialog("Database error: " + ex.getMessage());
                }
            });

            cancelButton.addActionListener(e -> dialog.dispose());

            buttonPanel.add(saveButton);
            buttonPanel.add(cancelButton);

            gbc.gridx = 0; gbc.gridy = 6; gbc.gridwidth = 2;
            gbc.anchor = GridBagConstraints.CENTER;
            panel.add(buttonPanel, gbc);

            dialog.add(panel);
            dialog.setVisible(true);
            
        } catch (SQLException e) {
            showErrorDialog("Error loading project: " + e.getMessage());
        }
    }
    
    private void deleteSelectedProject() {
        int selectedRow = projectTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Pilih proyek yang akan dihapus!");
            return;
        }
        
        int projectId = (Integer) projectTableModel.getValueAt(selectedRow, 0);
        String projectName = (String) projectTableModel.getValueAt(selectedRow, 1);
        
        int choice = JOptionPane.showConfirmDialog(this,
            "Yakin ingin menghapus proyek '" + projectName + "'?\nSemua data terkait akan dihapus!",
            "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
        
        if (choice == JOptionPane.YES_OPTION) {
            try {
                if (projectDAO.deleteProject(projectId)) {
                    JOptionPane.showMessageDialog(this, "Proyek berhasil dihapus!");
                    loadProjectData();
                    loadAssignmentData();
                } else {
                    JOptionPane.showMessageDialog(this, "Gagal menghapus proyek!");
                }
            } catch (SQLException e) {
                showErrorDialog("Database error: " + e.getMessage());
            }
        }
    }
    
    private void showEmployeeDetail() {
        int selectedRow = employeeTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Pilih pegawai untuk melihat detail!");
            return;
        }
        
        int userId = (Integer) employeeTableModel.getValueAt(selectedRow, 0);
        String employeeName = (String) employeeTableModel.getValueAt(selectedRow, 1);
        
        // Show employee detail dialog with assignments and schedules
        JDialog dialog = new JDialog(this, "Detail Pegawai - " + employeeName, true);
        dialog.setSize(600, 400);
        dialog.setLocationRelativeTo(this);
        
        JTabbedPane tabbedPane = new JTabbedPane();
        
        // Assignments tab
        JPanel assignmentPanel = new JPanel(new BorderLayout());
        DefaultTableModel assignmentModel = new DefaultTableModel(
            new String[]{"Proyek", "Role", "Alokasi %", "Status"}, 0);
        JTable assignmentTable = new JTable(assignmentModel);
        
        try {
            List<ProjectAssignment> assignments = assignmentDAO.getAssignmentsByUserId(userId);
            for (ProjectAssignment assignment : assignments) {
                assignmentModel.addRow(new Object[]{
                    assignment.getProjectName(),
                    assignment.getRoleInProject(),
                    assignment.getAllocationPercentage() + "%",
                    assignment.getStatus()
                });
            }
        } catch (SQLException e) {
            showErrorDialog("Error loading assignments: " + e.getMessage());
        }
        
        assignmentPanel.add(new JScrollPane(assignmentTable), BorderLayout.CENTER);
        tabbedPane.addTab("Penugasan", assignmentPanel);
        
        // Schedules tab
        JPanel schedulePanel = new JPanel(new BorderLayout());
        DefaultTableModel scheduleModel = new DefaultTableModel(
            new String[]{"Tanggal", "Waktu Mulai", "Waktu Selesai", "Tipe", "Deskripsi"}, 0);
        JTable scheduleTable = new JTable(scheduleModel);
        
        try {
            List<EmployeeSchedule> schedules = scheduleDAO.getSchedulesByUserId(userId);
            for (EmployeeSchedule schedule : schedules) {
                scheduleModel.addRow(new Object[]{
                    schedule.getScheduleDate(),
                    schedule.getStartTime(),
                    schedule.getEndTime(),
                    schedule.getScheduleType(),
                    schedule.getDescription()
                });
            }
        } catch (SQLException e) {
            showErrorDialog("Error loading schedules: " + e.getMessage());
        }
        
        schedulePanel.add(new JScrollPane(scheduleTable), BorderLayout.CENTER);
        tabbedPane.addTab("Jadwal", schedulePanel);
        
        dialog.add(tabbedPane);
        dialog.setVisible(true);
    }
    
    private void showEditScheduleDialog() {
        int selectedRow = scheduleTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Pilih jadwal yang akan diedit!");
            return;
        }
        
        int scheduleId = (Integer) scheduleTableModel.getValueAt(selectedRow, 0);
        // Implementation for editing schedule - similar to add schedule dialog
        JOptionPane.showMessageDialog(this, "Fitur edit jadwal belum diimplementasi!");
    }
    
    private void deleteSelectedSchedule() {
        int selectedRow = scheduleTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Pilih jadwal yang akan dihapus!");
            return;
        }
        
        int scheduleId = (Integer) scheduleTableModel.getValueAt(selectedRow, 0);
        
        int choice = JOptionPane.showConfirmDialog(this,
            "Yakin ingin menghapus jadwal ini?",
            "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
        
        if (choice == JOptionPane.YES_OPTION) {
            try {
                if (scheduleDAO.deleteSchedule(scheduleId)) {
                    JOptionPane.showMessageDialog(this, "Jadwal berhasil dihapus!");
                    loadScheduleData();
                } else {
                    JOptionPane.showMessageDialog(this, "Gagal menghapus jadwal!");
                }
            } catch (SQLException e) {
                showErrorDialog("Database error: " + e.getMessage());
            }
        }
    }
    
    private void updateAssignmentStatus() {
        int selectedRow = assignmentTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Pilih assignment yang akan diupdate!");
            return;
        }
        
        int assignmentId = (Integer) assignmentTableModel.getValueAt(selectedRow, 0);
        String currentStatus = (String) assignmentTableModel.getValueAt(selectedRow, 5);
        
        String[] statusOptions = {"assigned", "active", "completed", "removed"};
        String newStatus = (String) JOptionPane.showInputDialog(this,
            "Pilih status baru:",
            "Update Status Assignment",
            JOptionPane.QUESTION_MESSAGE,
            null,
            statusOptions,
            currentStatus);
        
        if (newStatus != null && !newStatus.equals(currentStatus)) {
            try {
                if (assignmentDAO.updateAssignmentStatus(assignmentId, newStatus)) {
                    JOptionPane.showMessageDialog(this, "Status berhasil diupdate!");
                    loadAssignmentData();
                } else {
                    JOptionPane.showMessageDialog(this, "Gagal update status!");
                }
            } catch (SQLException e) {
                showErrorDialog("Database error: " + e.getMessage());
            }
        }
    }
    
    private void checkScheduleConflicts() {
        // Implementation for checking schedule conflicts
        JOptionPane.showMessageDialog(this, "Fitur cek konflik jadwal belum diimplementasi!");
    }
    
    private void generateReport(JTextArea reportArea) {
        StringBuilder report = new StringBuilder();
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
        
        report.append("=".repeat(60)).append("\n");
        report.append("          LAPORAN RESOURCE MANAGEMENT PT TERADATA\n");
        report.append("=".repeat(60)).append("\n");
        report.append("Tanggal Generate: ").append(LocalDate.now().format(dateFormatter)).append("\n\n");
        
        try {
            // Project Summary
            List<Project> projects = projectDAO.getAllProjects();
            report.append("1. RINGKASAN PROYEK\n");
            report.append("-".repeat(30)).append("\n");
            report.append("Total Proyek: ").append(projects.size()).append("\n");
            
            long planningProjects = projects.stream().filter(p -> "planning".equals(p.getStatus())).count();
            long activeProjects = projects.stream().filter(p -> "active".equals(p.getStatus())).count();
            long completedProjects = projects.stream().filter(p -> "completed".equals(p.getStatus())).count();
            
            report.append("- Planning: ").append(planningProjects).append("\n");
            report.append("- Active: ").append(activeProjects).append("\n");
            report.append("- Completed: ").append(completedProjects).append("\n\n");
            
            // Employee Summary
            List<User> employees = userDAO.getEmployees();
            report.append("2. RINGKASAN PEGAWAI\n");
            report.append("-".repeat(30)).append("\n");
            report.append("Total Pegawai: ").append(employees.size()).append("\n\n");
            
            // Assignment Summary
            List<ProjectAssignment> assignments = assignmentDAO.getAllAssignments();
            report.append("3. RINGKASAN PENUGASAN\n");
            report.append("-".repeat(30)).append("\n");
            report.append("Total Assignment: ").append(assignments.size()).append("\n");
            
            long activeAssignments = assignments.stream().filter(a -> "active".equals(a.getStatus())).count();
            report.append("- Active Assignments: ").append(activeAssignments).append("\n\n");
            
            // Schedule Summary
            List<EmployeeSchedule> schedules = scheduleDAO.getAllSchedules();
            report.append("4. RINGKASAN JADWAL\n");
            report.append("-".repeat(30)).append("\n");
            report.append("Total Jadwal: ").append(schedules.size()).append("\n\n");
            
            // Project Details
            report.append("5. DETAIL PROYEK\n");
            report.append("-".repeat(30)).append("\n");
            for (Project project : projects) {
                report.append("Nama: ").append(project.getProjectName()).append("\n");
                report.append("Status: ").append(project.getStatus()).append("\n");
                report.append("Prioritas: ").append(project.getPriority()).append("\n");
                report.append("Periode: ").append(project.getStartDate().format(dateFormatter))
                      .append(" - ").append(project.getEndDate().format(dateFormatter)).append("\n");
                report.append("Skills: ").append(project.getRequiredSkills()).append("\n");
                report.append("-".repeat(50)).append("\n");
            }
            
        } catch (SQLException e) {
            report.append("Error generating report: ").append(e.getMessage()).append("\n");
        }
        
        reportArea.setText(report.toString());
    }
    
    private void logout() {
        int choice = JOptionPane.showConfirmDialog(this,
            "Yakin ingin logout?", "Konfirmasi Logout", JOptionPane.YES_NO_OPTION);
        
        if (choice == JOptionPane.YES_OPTION) {
            dispose();
            new LoginFrame().setVisible(true);
        }
    }
    
    private void showErrorDialog(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
