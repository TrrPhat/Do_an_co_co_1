package com.drivingapp.view.application.form;

import com.formdev.flatlaf.FlatClientProperties;
import com.drivingapp.model.User;
import com.drivingapp.model.Test;
import com.drivingapp.model.LicenseType;
import com.drivingapp.view.application.Application;
import com.drivingapp.controller.TestController;
import com.drivingapp.controller.QuestionController;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.sql.*;
import java.util.List;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumnModel;

public class FormTestHistory extends JPanel {
    private final TestController testController;
    private final QuestionController questionController;
    private JTable historyTable;
    private JScrollPane scrollPane;
    private JPanel headerPanel;
    private JLabel titleLabel;
    private JComboBox<LicenseType> licenseTypeCombo;
    private DefaultTableModel tableModel;
    private JLabel valueLabel;
    
    public FormTestHistory() throws SQLException {
        this.testController = new TestController();
        this.questionController = new QuestionController();
        initComponents();
        setupLayout();
        loadLicenseTypes();
        loadTestHistory();
    }

    private void initComponents() {
        // Initialize header panel
        headerPanel = new JPanel(new BorderLayout());
        titleLabel = new JLabel("Lịch sử thi");
        titleLabel.putClientProperty(FlatClientProperties.STYLE, ""
                + "font:bold +4");
        headerPanel.add(titleLabel, BorderLayout.NORTH);
        
        // Initialize combo box panel
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        licenseTypeCombo = new JComboBox<>();
        filterPanel.add(new JLabel("Loại bằng:"));
        filterPanel.add(licenseTypeCombo);
        headerPanel.add(filterPanel, BorderLayout.CENTER);
        
        // Initialize table
        String[] columns = {"ID", "Thời gian bắt đầu", "Thời gian kết thúc", "Điểm", "Kết quả"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        historyTable = new JTable(tableModel);
        historyTable.setRowHeight(30);
        historyTable.getTableHeader().setReorderingAllowed(false);
        
        // Set column widths
        TableColumnModel columnModel = historyTable.getColumnModel();
        columnModel.getColumn(0).setPreferredWidth(50);
        columnModel.getColumn(1).setPreferredWidth(150);
        columnModel.getColumn(2).setPreferredWidth(150);
        columnModel.getColumn(3).setPreferredWidth(100);
        columnModel.getColumn(4).setPreferredWidth(100);
        
        scrollPane = new JScrollPane(historyTable);
        
        // Add action listener to combo box
        licenseTypeCombo.addActionListener(e -> loadTestHistory());
    }

    private void loadLicenseTypes() {
        try {
            List<LicenseType> licenseTypes = questionController.getAllLicenseTypes();
            licenseTypeCombo.removeAllItems();
            for (LicenseType type : licenseTypes) {
                licenseTypeCombo.addItem(type);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, 
                "Lỗi tải loại bằng lái: " + e.getMessage(),
                "Lỗi",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadTestHistory() {
        User currentUser = Application.getCurrentUser();
        LicenseType selectedLicenseType = (LicenseType) licenseTypeCombo.getSelectedItem();
        
        if (currentUser == null || selectedLicenseType == null) {
            return;
        }
        
        try {
            List<Test> tests = testController.getTestHistory(
                currentUser.getId(), selectedLicenseType.getId());
            
            tableModel.setRowCount(0);
            for (Test test : tests) {
                if (test.isCompleted()) {
                    tableModel.addRow(new Object[]{
                        test.getId(),
                        test.getStartTime(),
                        test.getEndTime(),
                        test.getScore(),
                        test.isPassed() ? "Đạt" : "Không đạt"
                    });
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, 
                "Lỗi tải lịch sử thi: " + e.getMessage(),
                "Lỗi",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private void setupLayout() {
        setLayout(new BorderLayout(0, 0));
        
        // Set sizes
        Dimension minSize = new Dimension(800, 600);
        Dimension prefSize = new Dimension(1000, 700);
        setMinimumSize(minSize);
        setPreferredSize(prefSize);
        
        // Add padding to the entire panel
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Setup header panel with proper size
        headerPanel.setPreferredSize(new Dimension(1000, 100));
        add(headerPanel, BorderLayout.NORTH);

        // Setup scroll pane with proper size
        scrollPane.setPreferredSize(new Dimension(1000, 500));
        scrollPane.setBorder(BorderFactory.createLoweredBevelBorder());
        add(scrollPane, BorderLayout.CENTER);
    }
    
    public int getSelectedLicenseTypeId() {
        LicenseType selectedItem = (LicenseType) licenseTypeCombo.getSelectedItem();
        return selectedItem != null ? selectedItem.getId() : -1;
    }

    public void addLicenseTypeChangeListener(ActionListener listener) {
        licenseTypeCombo.addActionListener(listener);
    }
} 