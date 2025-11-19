package com.drivingapp.view.application.form;

import com.formdev.flatlaf.FlatClientProperties;
import com.drivingapp.controller.QuestionController;
import com.drivingapp.model.Question;
import com.drivingapp.model.Category;
import com.drivingapp.model.LicenseType;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableColumnModel;
import java.sql.*;
import java.util.List;

public class FormCategoryQuestions extends JPanel {
    private final QuestionController questionController;
    private JTable questionTable;
    private JScrollPane scrollPane;
    private JPanel headerPanel;
    private JLabel titleLabel;
    private JComboBox<Category> categoryCombo;
    private JComboBox<LicenseType> licenseTypeCombo;
    private DefaultTableModel tableModel;
    
    public FormCategoryQuestions() throws SQLException {
        this.questionController = new QuestionController();
        initComponents();
        setupLayout();
        loadCategories();
        loadLicenseTypes();
        setupListeners();
    }
    
    // Custom cell renderer for multiline text
    private class MultiLineCellRenderer extends JTextArea implements TableCellRenderer {
        public MultiLineCellRenderer() {
            setLineWrap(true);
            setWrapStyleWord(true);
            setOpaque(true);
            setFont(new Font("SansSerif", Font.PLAIN, 12));
            setBorder(BorderFactory.createEmptyBorder(5, 8, 5, 8));
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            
            setText(value != null ? value.toString() : "");
            
            if (isSelected) {
                setBackground(table.getSelectionBackground());
                setForeground(table.getSelectionForeground());
            } else {
                // Alternating row colors
                if (row % 2 == 0) {
                    setBackground(Color.WHITE);
                } else {
                    setBackground(new Color(248, 248, 248));
                }
                setForeground(table.getForeground());
            }
            
            return this;
        }
    }
    
    private void initComponents() {
        headerPanel = new JPanel(new BorderLayout());
        titleLabel = new JLabel("Câu hỏi theo danh mục");
        
        categoryCombo = new JComboBox<>();
        licenseTypeCombo = new JComboBox<>();
        
        String[] columns = {"ID", "Câu hỏi", "Loại bằng", "Điểm liệt", "Giải thích"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
            
            @Override
            public Class<?> getColumnClass(int column) {
                if (column == 3) return Boolean.class;
                return String.class;
            }
        };
        questionTable = new JTable(tableModel);
        scrollPane = new JScrollPane(questionTable);
        
        // Configure table for better text display
        questionTable.setRowHeight(80);
        questionTable.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        
        // Custom cell renderer for multiline text
        MultiLineCellRenderer multiLineRenderer = new MultiLineCellRenderer();
        
        TableColumnModel columnModel = questionTable.getColumnModel();
        columnModel.getColumn(0).setPreferredWidth(50);    // ID
        columnModel.getColumn(0).setMaxWidth(60);
        columnModel.getColumn(1).setPreferredWidth(400);   // Content
        columnModel.getColumn(1).setCellRenderer(multiLineRenderer);
        columnModel.getColumn(2).setPreferredWidth(80);    // License Type
        columnModel.getColumn(2).setMaxWidth(90);
        columnModel.getColumn(3).setPreferredWidth(70);    // Critical
        columnModel.getColumn(3).setMaxWidth(80);
        columnModel.getColumn(4).setPreferredWidth(350);   // Explanation
        columnModel.getColumn(4).setCellRenderer(multiLineRenderer);

        // Style table
        questionTable.setFont(new Font("SansSerif", Font.PLAIN, 12));
        questionTable.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        questionTable.getTableHeader().setPreferredSize(new Dimension(0, 35));
        questionTable.setGridColor(new Color(230, 230, 230));
        questionTable.setSelectionBackground(new Color(184, 207, 229));
        
        // Style components
        titleLabel.putClientProperty(FlatClientProperties.STYLE, ""
                + "font:bold +0");
        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 18f));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        // Add filters to header
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 8));
        filterPanel.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 0));
        
        JLabel categoryLabel = new JLabel("Danh mục:");
        categoryLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        filterPanel.add(categoryLabel);
        
        categoryCombo.setPreferredSize(new Dimension(200, 30));
        filterPanel.add(categoryCombo);
        
        filterPanel.add(Box.createHorizontalStrut(20));
        
        JLabel licenseLabel = new JLabel("Loại bằng:");
        licenseLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        filterPanel.add(licenseLabel);
        
        licenseTypeCombo.setPreferredSize(new Dimension(100, 30));
        filterPanel.add(licenseTypeCombo);
        
        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(filterPanel, BorderLayout.EAST);
    }

    private void setupLayout() {
        setLayout(new BorderLayout(0, 0));
        
        // Set sizes
        Dimension minSize = new Dimension(1000, 700);
        Dimension prefSize = new Dimension(1200, 850);
        setMinimumSize(minSize);
        setPreferredSize(prefSize);
        
        // Add padding to the entire panel
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Setup header panel with proper size
        headerPanel.setPreferredSize(new Dimension(1000, 130));
        add(headerPanel, BorderLayout.NORTH);

        // Setup scroll pane with proper size
        scrollPane.setPreferredSize(new Dimension(1000, 600));
        scrollPane.setBorder(BorderFactory.createLoweredBevelBorder());
        add(scrollPane, BorderLayout.CENTER);
    }
    
    private void setupListeners() {
        categoryCombo.addActionListener(e -> loadQuestions());
        licenseTypeCombo.addActionListener(e -> loadQuestions());
    }
    
    private void loadCategories() {
        try {
            List<Category> categories = questionController.getAllCategories();
            categoryCombo.removeAllItems();
            for (Category category : categories) {
                categoryCombo.addItem(category);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, 
                "Không thể tải danh mục: " + e.getMessage(),
                "Lỗi",
                JOptionPane.ERROR_MESSAGE);
        }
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
                "Không thể tải loại bằng lái: " + e.getMessage(),
                "Lỗi",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void loadQuestions() {
        Category category = (Category) categoryCombo.getSelectedItem();
        LicenseType licenseType = (LicenseType) licenseTypeCombo.getSelectedItem();
        
        if (category == null || licenseType == null) {
            return;
        }
        
        try {
            List<Question> questions = questionController.getQuestionsByCategory(
                category.getId(), licenseType.getId());
            
            tableModel.setRowCount(0);
            for (Question question : questions) {
                tableModel.addRow(new Object[]{
                    question.getId(),
                    question.getContent(),
                    question.getLicenseCode(),
                    question.isCritical(),
                    question.getExplanation()
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, 
                "Không thể tải câu hỏi: " + e.getMessage(),
                "Lỗi",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    public int getSelectedCategoryId() {
        Category selectedItem = (Category) categoryCombo.getSelectedItem();
        return selectedItem != null ? selectedItem.getId() : -1;
    }
    
    public int getSelectedLicenseTypeId() {
        LicenseType selectedItem = (LicenseType) licenseTypeCombo.getSelectedItem();
        return selectedItem != null ? selectedItem.getId() : -1;
    }

    public void addCategoryChangeListener(ActionListener listener) {
        categoryCombo.addActionListener(listener);
    }

    public void addLicenseTypeChangeListener(ActionListener listener) {
        licenseTypeCombo.addActionListener(listener);
    }
} 