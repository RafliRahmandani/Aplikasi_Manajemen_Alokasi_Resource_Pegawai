package com.teradata.resourcemanagement.gui;

import com.teradata.resourcemanagement.dao.*;
import com.teradata.resourcemanagement.model.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * Employee Main Frame - Interface utama untuk Employee/Pegawai
 */
public class EmployeeMainFrame extends JFrame {
    private User currentUser;
    private JTabbedPane tabbedPane;
    
    // DAOs
    private ProjectAssignmentDAO assignmentDAO;
    private EmployeeScheduleDAO scheduleDAO;
    private NotificationDAO notificationDAO;
    
    // Components
    private JTable scheduleTable, assignmentTable, notificationTable;
    private DefaultTableModel scheduleTableModel, assignmentTableModel, notificationTableModel;
    private JLabel notificationCountLabel;
    
    public EmployeeMainFrame(User user) {
        this.currentUser = user;
        initializeDAOs();
        initializeComponents();
        setupLayout();
        setupEventHandlers();
        loadData();
        
        setTitle("PT Teradata - Employee Dashboard (" + user.getFullName() + ")");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setLocationRelativeTo(null);
    }
    
    private void initializeDAOs() {
        assignmentDAO = new ProjectAssignmentDAO();
        scheduleDAO = new EmployeeScheduleDAO();
        notificationDAO = new NotificationDAO();
    }
    
    private void initializeComponents() {
        tabbedPane = new JTabbedPane();

        // Inisialisasi table models
        scheduleTableModel = new DefaultTableModel(
            new String[]{"ID", "Tanggal", "Waktu Mulai", "Waktu Selesai", "Tipe", "Deskripsi", "Proyek"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        assignmentTableModel = new DefaultTableModel(
            new String[]{"ID", "Proyek", "Role", "Alokasi %", "Status", "Tanggal Assigned"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        notificationTableModel = new DefaultTableModel(
            new String[]{"ID", "Judul", "Pesan", "Tipe", "Status", "Tanggal"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        // Inisialisasi JTable
        scheduleTable = new JTable(scheduleTableModel);
        assignmentTable = new JTable(assignmentTableModel);
        notificationTable = new JTable(notificationTableModel);

        setupTable(scheduleTable);
        setupTable(assignmentTable);
        setupTable(notificationTable);

        // Notification count
        notificationCountLabel = new JLabel("0");
        notificationCountLabel.setForeground(Color.RED);
        notificationCountLabel.setFont(new Font("Arial", Font.BOLD, 12));
    }
    
    private void setupEventHandlers() {
        // Additional event handlers can be added here
    }
    
    private void loadData() {
        loadScheduleData();
        loadAssignmentData();
        loadNotificationData();
    }
    
    private void loadScheduleData() {
        try {
            List<EmployeeSchedule> schedules = scheduleDAO.getSchedulesByUserId(currentUser.getUserId());
            scheduleTableModel.setRowCount(0);
            
            for (EmployeeSchedule schedule : schedules) {
                scheduleTableModel.addRow(new Object[]{
                    schedule.getScheduleId(),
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
            List<ProjectAssignment> assignments = assignmentDAO.getAssignmentsByUserId(currentUser.getUserId());
            assignmentTableModel.setRowCount(0);
            
            for (ProjectAssignment assignment : assignments) {
                assignmentTableModel.addRow(new Object[]{
                    assignment.getAssignmentId(),
                    assignment.getProjectName(),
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
    
    private void loadNotificationData() {
        try {
            List<Notification> notifications = notificationDAO.getNotificationsByUserId(currentUser.getUserId());
            notificationTableModel.setRowCount(0);
            
            int unreadCount = 0;
            for (Notification notification : notifications) {
                notificationTableModel.addRow(new Object[]{
                    notification.getNotificationId(),
                    notification.getTitle(),
                    notification.getMessage(),
                    notification.getType(),
                    notification.isRead() ? "Dibaca" : "Belum dibaca",
                    notification.getCreatedAt().toLocalDateTime().format(
                        DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm")
                    )
                });
                
                if (!notification.isRead()) {
                    unreadCount++;
                }
            }
            
            notificationCountLabel.setText(String.valueOf(unreadCount));
        } catch (SQLException e) {
            showErrorDialog("Error loading notification data: " + e.getMessage());
        }
    }
    
    private void showAddScheduleDialog() {
        JDialog dialog = new JDialog(this, "Tambah Jadwal Pribadi", true);
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(this);
        
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        
        JTextField dateField = new JTextField(LocalDate.now().toString(), 15);
        JTextField startTimeField = new JTextField("09:00", 15);
        JTextField endTimeField = new JTextField("17:00", 15);
        JComboBox<String> typeCombo = new JComboBox<>(new String[]{"work", "meeting", "leave", "training"});
        JTextArea descArea = new JTextArea(3, 15);
        
        // Layout
        gbc.gridx = 0; gbc.gridy = 0; gbc.anchor = GridBagConstraints.WEST;
        panel.add(new JLabel("Tanggal (YYYY-MM-DD):"), gbc);
        gbc.gridx = 1; panel.add(dateField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Waktu Mulai (HH:MM):"), gbc);
        gbc.gridx = 1; panel.add(startTimeField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("Waktu Selesai (HH:MM):"), gbc);
        gbc.gridx = 1; panel.add(endTimeField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 3;
        panel.add(new JLabel("Tipe:"), gbc);
        gbc.gridx = 1; panel.add(typeCombo, gbc);
        
        gbc.gridx = 0; gbc.gridy = 4;
        panel.add(new JLabel("Deskripsi:"), gbc);
        gbc.gridx = 1; panel.add(new JScrollPane(descArea), gbc);
        
        JPanel buttonPanel = new JPanel();
        JButton saveButton = new JButton("Simpan");
        JButton cancelButton = new JButton("Batal");
        
        saveButton.addActionListener(e -> {
            try {
                LocalDate date = LocalDate.parse(dateField.getText().trim());
                LocalTime startTime = LocalTime.parse(startTimeField.getText().trim());
                LocalTime endTime = LocalTime.parse(endTimeField.getText().trim());
                
                if (endTime.isBefore(startTime)) {
                    JOptionPane.showMessageDialog(dialog, "Waktu selesai harus setelah waktu mulai!");
                    return;
                }
                
                // Check for conflicts
                List<EmployeeSchedule> conflicts = scheduleDAO.findConflictingSchedules(
                    currentUser.getUserId(), date, startTime, endTime, 0
                );
                
                if (!conflicts.isEmpty()) {
                    StringBuilder conflictMsg = new StringBuilder("Ditemukan konflik jadwal:\n");
                    for (EmployeeSchedule conflict : conflicts) {
                        conflictMsg.append("- ").append(conflict.getStartTime())
                                  .append(" - ").append(conflict.getEndTime())
                                  .append(" (").append(conflict.getDescription()).append(")\n");
                    }
                    conflictMsg.append("\nLanjutkan?");
                    
                    int choice = JOptionPane.showConfirmDialog(dialog, conflictMsg.toString(),
                        "Konflik Jadwal", JOptionPane.YES_NO_OPTION);
                    if (choice != JOptionPane.YES_OPTION) {
                        return;
                    }
                    
                    // Create notification for conflict
                    Notification notification = new Notification(
                        currentUser.getUserId(),
                        "Konflik Jadwal Terdeteksi",
                        "Jadwal baru pada " + date + " berpotensi konflik dengan jadwal lain.",
                        "schedule_conflict"
                    );
                    notificationDAO.insertNotification(notification);
                }
                
                EmployeeSchedule schedule = new EmployeeSchedule(
                    currentUser.getUserId(),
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
                    loadNotificationData();
                } else {
                    JOptionPane.showMessageDialog(dialog, "Gagal menambahkan jadwal!");
                }
            } catch (DateTimeParseException ex) {
                JOptionPane.showMessageDialog(dialog, "Format tanggal/waktu salah! Gunakan format yang benar.");
            } catch (SQLException ex) {
                showErrorDialog("Database error: " + ex.getMessage());
            }
        });
        
        cancelButton.addActionListener(e -> dialog.dispose());
        
        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);
        
        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2;
        panel.add(buttonPanel, gbc);
        
        dialog.add(panel);
        dialog.setVisible(true);
    }
    
    private void showEditScheduleDialog() {
        int selectedRow = scheduleTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Pilih jadwal yang akan diedit!");
            return;
        }
        
        int scheduleId = (Integer) scheduleTableModel.getValueAt(selectedRow, 0);
        LocalDate currentDate = (LocalDate) scheduleTableModel.getValueAt(selectedRow, 1);
        LocalTime currentStartTime = (LocalTime) scheduleTableModel.getValueAt(selectedRow, 2);
        LocalTime currentEndTime = (LocalTime) scheduleTableModel.getValueAt(selectedRow, 3);
        String currentType = (String) scheduleTableModel.getValueAt(selectedRow, 4);
        String currentDesc = (String) scheduleTableModel.getValueAt(selectedRow, 5);
        
        JDialog dialog = new JDialog(this, "Edit Jadwal", true);
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(this);
        
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        
        JTextField dateField = new JTextField(currentDate.toString(), 15);
        JTextField startTimeField = new JTextField(currentStartTime.toString(), 15);
        JTextField endTimeField = new JTextField(currentEndTime.toString(), 15);
        JComboBox<String> typeCombo = new JComboBox<>(new String[]{"work", "meeting", "leave", "training"});
        typeCombo.setSelectedItem(currentType);
        JTextArea descArea = new JTextArea(currentDesc, 3, 15);
        
        // Layout components (similar to add dialog)
        gbc.gridx = 0; gbc.gridy = 0; gbc.anchor = GridBagConstraints.WEST;
        panel.add(new JLabel("Tanggal (YYYY-MM-DD):"), gbc);
        gbc.gridx = 1; panel.add(dateField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Waktu Mulai (HH:MM):"), gbc);
        gbc.gridx = 1; panel.add(startTimeField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("Waktu Selesai (HH:MM):"), gbc);
        gbc.gridx = 1; panel.add(endTimeField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 3;
        panel.add(new JLabel("Tipe:"), gbc);
        gbc.gridx = 1; panel.add(typeCombo, gbc);
        
        gbc.gridx = 0; gbc.gridy = 4;
        panel.add(new JLabel("Deskripsi:"), gbc);
        gbc.gridx = 1; panel.add(new JScrollPane(descArea), gbc);
        
        JPanel buttonPanel = new JPanel();
        JButton updateButton = new JButton("Update");
        JButton cancelButton = new JButton("Batal");
        
        updateButton.addActionListener(e -> {
            try {
                LocalDate date = LocalDate.parse(dateField.getText().trim());
                LocalTime startTime = LocalTime.parse(startTimeField.getText().trim());
                LocalTime endTime = LocalTime.parse(endTimeField.getText().trim());
                
                if (endTime.isBefore(startTime)) {
                    JOptionPane.showMessageDialog(dialog, "Waktu selesai harus setelah waktu mulai!");
                    return;
                }
                
                // Check for conflicts (excluding current schedule)
                List<EmployeeSchedule> conflicts = scheduleDAO.findConflictingSchedules(
                    currentUser.getUserId(), date, startTime, endTime, scheduleId
                );
                
                if (!conflicts.isEmpty()) {
                    int choice = JOptionPane.showConfirmDialog(dialog,
                        "Ditemukan konflik jadwal! Lanjutkan?",
                        "Konflik Jadwal", JOptionPane.YES_NO_OPTION);
                    if (choice != JOptionPane.YES_OPTION) {
                        return;
                    }
                }
                
                EmployeeSchedule schedule = new EmployeeSchedule();
                schedule.setScheduleId(scheduleId);
                schedule.setUserId(currentUser.getUserId());
                schedule.setScheduleDate(date);
                schedule.setStartTime(startTime);
                schedule.setEndTime(endTime);
                schedule.setScheduleType(typeCombo.getSelectedItem().toString());
                schedule.setDescription(descArea.getText().trim());
                
                if (scheduleDAO.updateSchedule(schedule)) {
                    JOptionPane.showMessageDialog(dialog, "Jadwal berhasil diupdate!");
                    dialog.dispose();
                    loadScheduleData();
                } else {
                    JOptionPane.showMessageDialog(dialog, "Gagal update jadwal!");
                }
            } catch (DateTimeParseException ex) {
                JOptionPane.showMessageDialog(dialog, "Format tanggal/waktu salah!");
            } catch (SQLException ex) {
                showErrorDialog("Database error: " + ex.getMessage());
            }
        });
        
        cancelButton.addActionListener(e -> dialog.dispose());
        
        buttonPanel.add(updateButton);
        buttonPanel.add(cancelButton);
        
        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2;
        panel.add(buttonPanel, gbc);
        
        dialog.add(panel);
        dialog.setVisible(true);
    }
    
    private void deleteSelectedSchedule() {
        int selectedRow = scheduleTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Pilih jadwal yang akan dihapus!");
            return;
        }
        
        int scheduleId = (Integer) scheduleTableModel.getValueAt(selectedRow, 0);
        LocalDate scheduleDate = (LocalDate) scheduleTableModel.getValueAt(selectedRow, 1);
        
        int choice = JOptionPane.showConfirmDialog(this,
            "Yakin ingin menghapus jadwal pada tanggal " + scheduleDate + "?",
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
    
    private void showProjectDetail() {
        int selectedRow = assignmentTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Pilih proyek untuk melihat detail!");
            return;
        }
        
        String projectName = (String) assignmentTableModel.getValueAt(selectedRow, 1);
        String role = (String) assignmentTableModel.getValueAt(selectedRow, 2);
        String allocation = (String) assignmentTableModel.getValueAt(selectedRow, 3);
        String status = (String) assignmentTableModel.getValueAt(selectedRow, 4);
        LocalDate assignedDate = (LocalDate) assignmentTableModel.getValueAt(selectedRow, 5);
        
        JDialog dialog = new JDialog(this, "Detail Proyek - " + projectName, true);
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(this);
        
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;
        
        Font labelFont = new Font("Arial", Font.BOLD, 12);
        Font valueFont = new Font("Arial", Font.PLAIN, 12);
        
        gbc.gridx = 0; gbc.gridy = 0;
        JLabel nameLabel = new JLabel("Nama Proyek:");
        nameLabel.setFont(labelFont);
        panel.add(nameLabel, gbc);
        gbc.gridx = 1;
        JLabel nameValue = new JLabel(projectName);
        nameValue.setFont(valueFont);
        panel.add(nameValue, gbc);
        
        gbc.gridx = 0; gbc.gridy = 1;
        JLabel roleLabel = new JLabel("Role Anda:");
        roleLabel.setFont(labelFont);
        panel.add(roleLabel, gbc);
        gbc.gridx = 1;
        JLabel roleValue = new JLabel(role);
        roleValue.setFont(valueFont);
        panel.add(roleValue, gbc);
        
        gbc.gridx = 0; gbc.gridy = 2;
        JLabel allocationLabel = new JLabel("Alokasi:");
        allocationLabel.setFont(labelFont);
        panel.add(allocationLabel, gbc);
        gbc.gridx = 1;
        JLabel allocationValue = new JLabel(allocation);
        allocationValue.setFont(valueFont);
        panel.add(allocationValue, gbc);
        
        gbc.gridx = 0; gbc.gridy = 3;
        JLabel statusLabel = new JLabel("Status:");
        statusLabel.setFont(labelFont);
        panel.add(statusLabel, gbc);
        gbc.gridx = 1;
        JLabel statusValue = new JLabel(status);
        statusValue.setFont(valueFont);
        panel.add(statusValue, gbc);
        
        gbc.gridx = 0; gbc.gridy = 4;
        JLabel assignedLabel = new JLabel("Tanggal Assigned:");
        assignedLabel.setFont(labelFont);
        panel.add(assignedLabel, gbc);
        gbc.gridx = 1;
        JLabel assignedValue = new JLabel(assignedDate.format(DateTimeFormatter.ofPattern("dd-MM-yyyy")));
        assignedValue.setFont(valueFont);
        panel.add(assignedValue, gbc);
        
        JButton closeButton = new JButton("Tutup");
        closeButton.addActionListener(e -> dialog.dispose());
        
        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(20, 10, 10, 10);
        panel.add(closeButton, gbc);
        
        dialog.add(panel);
        dialog.setVisible(true);
    }
    
    private void markNotificationAsRead() {
        int selectedRow = notificationTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Pilih notifikasi yang akan ditandai sebagai dibaca!");
            return;
        }
        
        String status = (String) notificationTableModel.getValueAt(selectedRow, 4);
        if ("Dibaca".equals(status)) {
            JOptionPane.showMessageDialog(this, "Notifikasi sudah ditandai sebagai dibaca!");
            return;
        }
        
        int notificationId = (Integer) notificationTableModel.getValueAt(selectedRow, 0);
        
        try {
            if (notificationDAO.markAsRead(notificationId)) {
                JOptionPane.showMessageDialog(this, "Notifikasi ditandai sebagai dibaca!");
                loadNotificationData();
            } else {
                JOptionPane.showMessageDialog(this, "Gagal menandai notifikasi!");
            }
        } catch (SQLException e) {
            showErrorDialog("Database error: " + e.getMessage());
        }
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
        
        JLabel titleLabel = new JLabel("Employee Dashboard - " + currentUser.getFullName());
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titleLabel.setForeground(Color.WHITE);
        
        JPanel rightPanel = new JPanel(new FlowLayout());
        rightPanel.setOpaque(false);
        
        JLabel notifLabel = new JLabel("Notifikasi: ");
        notifLabel.setForeground(Color.WHITE);
        rightPanel.add(notifLabel);
        rightPanel.add(notificationCountLabel);
        
        JButton logoutButton = new JButton("Logout");
        logoutButton.setBackground(Color.WHITE);
        logoutButton.setForeground(new Color(0, 102, 204));
        logoutButton.addActionListener(e -> logout());
        rightPanel.add(logoutButton);
        
        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(rightPanel, BorderLayout.EAST);
        
        // Create tabs
        createScheduleTab();
        createAssignmentTab();
        createNotificationTab();
        createProfileTab();
        
        add(headerPanel, BorderLayout.NORTH);
        add(tabbedPane, BorderLayout.CENTER);
    }
    
    private void createScheduleTab() {
        JPanel schedulePanel = new JPanel(new BorderLayout());
        
        // Buttons Panel
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton addScheduleButton = new JButton("Tambah Jadwal");
        JButton editScheduleButton = new JButton("Edit Jadwal");
        JButton deleteScheduleButton = new JButton("Hapus Jadwal");
        JButton refreshScheduleButton = new JButton("Refresh");
        
        buttonPanel.add(addScheduleButton);
        buttonPanel.add(editScheduleButton);
        buttonPanel.add(deleteScheduleButton);
        buttonPanel.add(refreshScheduleButton);
        
        // Event handlers
        addScheduleButton.addActionListener(e -> showAddScheduleDialog());
        editScheduleButton.addActionListener(e -> showEditScheduleDialog());
        deleteScheduleButton.addActionListener(e -> deleteSelectedSchedule());
        refreshScheduleButton.addActionListener(e -> loadScheduleData());
        
        schedulePanel.add(buttonPanel, BorderLayout.NORTH);
        schedulePanel.add(new JScrollPane(scheduleTable), BorderLayout.CENTER);
        
        tabbedPane.addTab("Jadwal Saya", schedulePanel);
    }
    
    private void createAssignmentTab() {
        JPanel assignmentPanel = new JPanel(new BorderLayout());
        
        // Buttons Panel
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton refreshAssignmentButton = new JButton("Refresh");
        JButton viewProjectButton = new JButton("Lihat Detail Proyek");
        
        buttonPanel.add(refreshAssignmentButton);
        buttonPanel.add(viewProjectButton);
        
        refreshAssignmentButton.addActionListener(e -> loadAssignmentData());
        viewProjectButton.addActionListener(e -> showProjectDetail());
        
        assignmentPanel.add(buttonPanel, BorderLayout.NORTH);
        assignmentPanel.add(new JScrollPane(assignmentTable), BorderLayout.CENTER);
        
        tabbedPane.addTab("Proyek Saya", assignmentPanel);
    }
    
    private void createNotificationTab() {
        JPanel notificationPanel = new JPanel(new BorderLayout());
        
        // Buttons Panel
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton markReadButton = new JButton("Tandai Dibaca");
        JButton refreshNotificationButton = new JButton("Refresh");
        
        buttonPanel.add(markReadButton);
        buttonPanel.add(refreshNotificationButton);
        
        markReadButton.addActionListener(e -> markNotificationAsRead());
        refreshNotificationButton.addActionListener(e -> loadNotificationData());
        
        notificationPanel.add(buttonPanel, BorderLayout.NORTH);
        notificationPanel.add(new JScrollPane(notificationTable), BorderLayout.CENTER);
        
        tabbedPane.addTab("Notifikasi", notificationPanel);
    }
    
    private void createProfileTab() {
        JPanel profilePanel = new JPanel(new BorderLayout());
        profilePanel.add(new JLabel("Profile Information Here"));
        add(profilePanel, BorderLayout.CENTER);
        
        // Profile Info Panel
        JPanel infoPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;
        
        Font labelFont = new Font("Arial", Font.BOLD, 14);
        Font valueFont = new Font("Arial", Font.PLAIN, 14);
        
        gbc.gridx = 0; gbc.gridy = 0;
        JLabel nameLabel = new JLabel("Nama Lengkap:");
        nameLabel.setFont(labelFont);
        infoPanel.add(nameLabel, gbc);
        gbc.gridx = 1;
        JLabel nameValue = new JLabel(currentUser.getFullName());
        nameValue.setFont(valueFont);
        infoPanel.add(nameValue, gbc);
        
        gbc.gridx = 0; gbc.gridy = 1;
        JLabel usernameLabel = new JLabel("Username:");
        usernameLabel.setFont(labelFont);
        infoPanel.add(usernameLabel, gbc);
        gbc.gridx = 1;
        JLabel usernameValue = new JLabel(currentUser.getUsername());
        usernameValue.setFont(valueFont);
        infoPanel.add(usernameValue, gbc);
        
        gbc.gridx = 0; gbc.gridy = 2;
        JLabel emailLabel = new JLabel("Email:");
        emailLabel.setFont(labelFont);
        infoPanel.add(emailLabel, gbc);
        gbc.gridx = 1;
        JLabel emailValue = new JLabel(currentUser.getEmail());
        emailValue.setFont(valueFont);
        infoPanel.add(emailValue, gbc);
        
        gbc.gridx = 0; gbc.gridy = 3;
        JLabel deptLabel = new JLabel("Department:");
        deptLabel.setFont(labelFont);
        infoPanel.add(deptLabel, gbc);
        gbc.gridx = 1;
        JLabel deptValue = new JLabel(currentUser.getDepartment());
        deptValue.setFont(valueFont);
        infoPanel.add(deptValue, gbc);
        
        gbc.gridx = 0; gbc.gridy = 4;
        JLabel skillsLabel = new JLabel("Skills:");
        skillsLabel.setFont(labelFont);
        infoPanel.add(skillsLabel, gbc);
        gbc.gridx = 1;
        JTextArea skillsValue = new JTextArea(currentUser.getSkills(), 3, 30);
        skillsValue.setFont(valueFont);
        skillsValue.setEditable(false);
        skillsValue.setBackground(infoPanel.getBackground());
        infoPanel.add(new JScrollPane(skillsValue), gbc);
        
        // Performance Summary Panel
        JPanel performancePanel = new JPanel();
        performancePanel.setBorder(BorderFactory.createTitledBorder("Ringkasan Kinerja"));
        performancePanel.setLayout(new BoxLayout(performancePanel, BoxLayout.Y_AXIS));
        
        JLabel totalProjectsLabel = new JLabel("Total Proyek: Loading...");
        JLabel activeProjectsLabel = new JLabel("Proyek Aktif: Loading...");
        JLabel completedProjectsLabel = new JLabel("Proyek Selesai: Loading...");
        
        performancePanel.add(totalProjectsLabel);
        performancePanel.add(activeProjectsLabel);
        performancePanel.add(completedProjectsLabel);
        
        // Load performance data
        SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                try {
                    List<ProjectAssignment> assignments = assignmentDAO.getAssignmentsByUserId(currentUser.getUserId());
                    int total = assignments.size();
                    long active = assignments.stream().filter(a -> "active".equals(a.getStatus())).count();
                    long completed = assignments.stream().filter(a -> "completed".equals(a.getStatus())).count();
                    
                    SwingUtilities.invokeLater(() -> {
                        totalProjectsLabel.setText("Total Proyek: " + total);
                        activeProjectsLabel.setText("Proyek Aktif: " + active);
                        completedProjectsLabel.setText("Proyek Selesai: " + completed);
                    });
                } catch (SQLException e) {
                    SwingUtilities.invokeLater(() -> {
                        totalProjectsLabel.setText("Error loading data");
                    });
                }
                return null;
            }
        };
        worker.execute();
        
        profilePanel.add(infoPanel, BorderLayout.CENTER);
        profilePanel.add(performancePanel, BorderLayout.SOUTH);
        
        tabbedPane.addTab("Profil Saya", profilePanel);
    }
}