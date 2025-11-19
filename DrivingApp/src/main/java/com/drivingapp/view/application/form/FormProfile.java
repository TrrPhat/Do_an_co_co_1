package com.drivingapp.view.application.form;

import com.formdev.flatlaf.FlatClientProperties;
import com.drivingapp.service.ProfileService;
import com.drivingapp.view.application.Application;
import com.drivingapp.model.User;
import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

public class FormProfile extends JPanel {
    private JPanel headerPanel;
    private JLabel titleLabel;
    private JPanel contentPanel;
    private JTextField usernameField;
    private JTextField emailField;
    private JTextField fullNameField;
    private JPasswordField currentPasswordField;
    private JPasswordField newPasswordField;
    private JPasswordField confirmPasswordField;
    private JButton saveButton;
    private JButton changePasswordButton;
    
    private final ProfileService profileService;
    private int currentUserId;
    
    public FormProfile() {
        profileService = new ProfileService();
        initComponents();
        setupLayout();
        setupListeners();
        
        User currentUser = Application.getCurrentUser();
        if (currentUser != null) {
            setUserData(
                currentUser.getId(),
                currentUser.getUsername(),
                currentUser.getEmail(),
                currentUser.getFullName()
            );
        } else {
            JOptionPane.showMessageDialog(this,
                "Vui lòng đăng nhập lại để cập nhật thông tin",
                "Lỗi",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private void initComponents() {
        // Initialize components
        headerPanel = new JPanel(new BorderLayout());
        titleLabel = new JLabel("Thông tin cá nhân");
        contentPanel = new JPanel(new GridBagLayout());
        
        usernameField = new JTextField(20);
        emailField = new JTextField(20);
        fullNameField = new JTextField(20);
        currentPasswordField = new JPasswordField(20);
        newPasswordField = new JPasswordField(20);
        confirmPasswordField = new JPasswordField(20);
        saveButton = new JButton("Lưu thay đổi");
        changePasswordButton = new JButton("Đổi mật khẩu");
        
        // Style components
        titleLabel.putClientProperty(FlatClientProperties.STYLE, "font:bold");

        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Add components to content panel
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(5, 5, 5, 5);
        
        // Personal Info Section
        addSection(contentPanel, "Thông tin cá nhân", gbc);
        addField(contentPanel, "Tên đăng nhập:", usernameField, gbc);
        addField(contentPanel, "Email:", emailField, gbc);
        addField(contentPanel, "Họ và tên:", fullNameField, gbc);
        addButton(contentPanel, saveButton, gbc);
        
        // Password Section
        addSection(contentPanel, "Đổi mật khẩu", gbc);
        addField(contentPanel, "Mật khẩu hiện tại:", currentPasswordField, gbc);
        addField(contentPanel, "Mật khẩu mới:", newPasswordField, gbc);
        addField(contentPanel, "Xác nhận mật khẩu:", confirmPasswordField, gbc);
        addButton(contentPanel, changePasswordButton, gbc);
        
        // Add header
        headerPanel.add(titleLabel, BorderLayout.WEST);
    }

    private void addSection(JPanel panel, String title, GridBagConstraints gbc) {
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.gridx = 0;
        gbc.gridy++;
        gbc.insets = new Insets(20, 5, 10, 5);
        
        JLabel sectionLabel = new JLabel(title);
        sectionLabel.putClientProperty(FlatClientProperties.STYLE, ""
                + "font:+bold");
        panel.add(sectionLabel, gbc);
        
        gbc.insets = new Insets(5, 5, 5, 5);
    }

    private void addField(JPanel panel, String label, JComponent field, GridBagConstraints gbc) {
        gbc.gridwidth = 1;
        gbc.gridx = 0;
        gbc.gridy++;
        panel.add(new JLabel(label), gbc);
        
        gbc.gridx = 1;
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        panel.add(field, gbc);
    }

    private void addButton(JPanel panel, JButton button, GridBagConstraints gbc) {
        gbc.gridx = 1;
        gbc.gridy++;
        gbc.gridwidth = 1;
        gbc.anchor = GridBagConstraints.EAST;
        panel.add(button, gbc);
    }

    private void setupLayout() {
        setLayout(new BorderLayout());
        add(headerPanel, BorderLayout.NORTH);
        
        // Wrap content panel in a scroll pane
        JScrollPane scrollPane = new JScrollPane(contentPanel);
        scrollPane.setBorder(null);
        add(scrollPane, BorderLayout.CENTER);
    }
    
    private void setupListeners() {
        saveButton.addActionListener(e -> handleSaveProfile());
        changePasswordButton.addActionListener(e -> handleChangePassword());
    }
    
    private void handleSaveProfile() {
        if (currentUserId <= 0) {
            JOptionPane.showMessageDialog(this,
                "Không thể cập nhật thông tin. Vui lòng đăng nhập lại.",
                "Lỗi",
                JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        String email = emailField.getText().trim();
        String fullName = fullNameField.getText().trim();
        
        // Validation
        if (email.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Email không được để trống",
                "Lỗi",
                JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        try {
            // Check if email is taken by another user
            if (profileService.isEmailTaken(currentUserId, email)) {
                JOptionPane.showMessageDialog(this,
                    "Email này đã được sử dụng bởi người dùng khác",
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            // Update profile
            if (profileService.updateProfile(currentUserId, email, fullName)) {
                // Update current user in Application
                User currentUser = Application.getCurrentUser();
                if (currentUser != null) {
                    currentUser.setEmail(email);
                    currentUser.setFullName(fullName);
                }
                
                JOptionPane.showMessageDialog(this,
                    "Cập nhật thông tin thành công",
                    "Thành công",
                    JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this,
                    "Không thể cập nhật thông tin. Vui lòng kiểm tra lại thông tin nhập vào.",
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                "Lỗi cập nhật thông tin: " + ex.getMessage(),
                "Lỗi",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void handleChangePassword() {
        if (currentUserId <= 0) {
            JOptionPane.showMessageDialog(this,
                "Không thể đổi mật khẩu. Vui lòng đăng nhập lại.",
                "Lỗi",
                JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        String currentPassword = new String(currentPasswordField.getPassword());
        String newPassword = new String(newPasswordField.getPassword());
        String confirmPassword = new String(confirmPasswordField.getPassword());
        
        // Validation
        if (currentPassword.isEmpty() || newPassword.isEmpty() || confirmPassword.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Vui lòng điền đầy đủ thông tin mật khẩu",
                "Lỗi",
                JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (!newPassword.equals(confirmPassword)) {
            JOptionPane.showMessageDialog(this,
                "Mật khẩu mới và xác nhận mật khẩu không khớp",
                "Lỗi",
                JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        try {
            if (profileService.changePassword(currentUserId, currentPassword, newPassword)) {
                JOptionPane.showMessageDialog(this,
                    "Đổi mật khẩu thành công",
                    "Thành công",
                    JOptionPane.INFORMATION_MESSAGE);
                clearPasswordFields();
            } else {
                JOptionPane.showMessageDialog(this,
                    "Mật khẩu hiện tại không đúng",
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                "Lỗi đổi mật khẩu: " + ex.getMessage(),
                "Lỗi",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    public void setUserData(int userId, String username, String email, String fullName) {
        this.currentUserId = userId;
        usernameField.setText(username);
        emailField.setText(email);
        fullNameField.setText(fullName);
        
        // Make username field read-only
        usernameField.setEditable(false);
    }
    
    public String getUsername() {
        return usernameField.getText();
    }
    
    public String getEmail() {
        return emailField.getText();
    }
    
    public String getFullName() {
        return fullNameField.getText();
    }
    
    public String getCurrentPassword() {
        return new String(currentPasswordField.getPassword());
    }
    
    public String getNewPassword() {
        return new String(newPasswordField.getPassword());
    }
    
    public String getConfirmPassword() {
        return new String(confirmPasswordField.getPassword());
    }
    
    public void clearPasswordFields() {
        currentPasswordField.setText("");
        newPasswordField.setText("");
        confirmPasswordField.setText("");
    }
} 