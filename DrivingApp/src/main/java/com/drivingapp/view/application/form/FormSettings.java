package com.drivingapp.view.application.form;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.intellijthemes.*;
import com.drivingapp.utils.ThemeManager;
import javax.swing.*;
import java.awt.*;

public class FormSettings extends JPanel {
    private JPanel headerPanel;
    private JLabel titleLabel;
    private JPanel contentPanel;
    private JComboBox<ThemeItem> themeCombo;
    private JButton saveButton;
    private JButton resetButton;
    
    private static class ThemeItem {
        String name;
        String className;
        
        public ThemeItem(String name, String className) {
            this.name = name;
            this.className = className;
        }
        
        @Override
        public String toString() {
            return name;
        }
    }
    
    public FormSettings() {
        initComponents();
        setupLayout();
        setupListeners();
    }

    private void initComponents() {
        // Initialize components
        headerPanel = new JPanel(new BorderLayout());
        titleLabel = new JLabel("Cài đặt");
        contentPanel = new JPanel(new GridBagLayout());
        
        // Setup theme items
        ThemeItem[] themes = {
            new ThemeItem("Light", "com.formdev.flatlaf.FlatLightLaf"),
            new ThemeItem("Dark", "com.formdev.flatlaf.FlatDarkLaf"),
            new ThemeItem("IntelliJ Light", "com.formdev.flatlaf.intellijthemes.FlatLightFlatIJTheme"),
            new ThemeItem("IntelliJ Dark", "com.formdev.flatlaf.intellijthemes.FlatDarkFlatIJTheme"),
            new ThemeItem("Material Light", "com.formdev.flatlaf.intellijthemes.materialthemeuilite.FlatMaterialLighterIJTheme"),
            new ThemeItem("Material Dark", "com.formdev.flatlaf.intellijthemes.materialthemeuilite.FlatMaterialDarkerIJTheme"),
            new ThemeItem("Arc Dark", "com.formdev.flatlaf.intellijthemes.FlatArcDarkIJTheme"),
            new ThemeItem("Carbon", "com.formdev.flatlaf.intellijthemes.FlatCarbonIJTheme"),
            new ThemeItem("Cobalt 2", "com.formdev.flatlaf.intellijthemes.FlatCobalt2IJTheme"),
            new ThemeItem("Dracula", "com.formdev.flatlaf.intellijthemes.FlatDraculaIJTheme"),
            new ThemeItem("Monokai Pro", "com.formdev.flatlaf.intellijthemes.FlatMonokaiProIJTheme"),
            new ThemeItem("Nord", "com.formdev.flatlaf.intellijthemes.FlatNordIJTheme"),
            new ThemeItem("One Dark", "com.formdev.flatlaf.intellijthemes.FlatOneDarkIJTheme"),
            new ThemeItem("Solarized Dark", "com.formdev.flatlaf.intellijthemes.FlatSolarizedDarkIJTheme"),
            new ThemeItem("Solarized Light", "com.formdev.flatlaf.intellijthemes.FlatSolarizedLightIJTheme")
        };
        
        themeCombo = new JComboBox<>(themes);
        saveButton = new JButton("Lưu thay đổi");
        resetButton = new JButton("Khôi phục mặc định");
        
        // Style components
        titleLabel.putClientProperty(FlatClientProperties.STYLE, ""
                + "font:bold +4");
        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 18f));

        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Add components to content panel
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(5, 5, 5, 5);
        
        // Theme Section
        addSection(contentPanel, "Giao diện", gbc);
        addField(contentPanel, "Chủ đề:", themeCombo, gbc);
        
        // Preview Section
        addSection(contentPanel, "Xem trước", gbc);
        JPanel previewPanel = createPreviewPanel();
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.gridx = 0;
        gbc.gridy++;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        contentPanel.add(previewPanel, gbc);
        
        // Buttons
        addButtons(contentPanel, gbc);
        
        // Add header
        headerPanel.add(titleLabel, BorderLayout.WEST);
    }

    private JPanel createPreviewPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        panel.setPreferredSize(new Dimension(400, 200));
        
        // Add some sample components to preview theme
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        
        // Text field
        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(new JLabel("Text field:"), gbc);
        
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;
        panel.add(new JTextField("Sample text"), gbc);
        
        // Button
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        panel.add(new JButton("Sample Button"), gbc);
        
        // Checkbox
        gbc.gridy = 2;
        panel.add(new JCheckBox("Sample Checkbox"), gbc);
        
        // Radio buttons
        gbc.gridy = 3;
        ButtonGroup group = new ButtonGroup();
        JRadioButton radio1 = new JRadioButton("Option 1");
        JRadioButton radio2 = new JRadioButton("Option 2");
        group.add(radio1);
        group.add(radio2);
        
        JPanel radioPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        radioPanel.add(radio1);
        radioPanel.add(radio2);
        panel.add(radioPanel, gbc);
        
        return panel;
    }

    private void addSection(JPanel panel, String title, GridBagConstraints gbc) {
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.gridx = 0;
        gbc.gridy++;
        gbc.insets = new Insets(20, 5, 10, 5);
        
        JLabel sectionLabel = new JLabel(title);
        sectionLabel.putClientProperty(FlatClientProperties.STYLE, ""
                + "font:bold +2");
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
        gbc.fill = GridBagConstraints.HORIZONTAL;
        panel.add(field, gbc);
        gbc.fill = GridBagConstraints.NONE;
    }

    private void addButtons(JPanel panel, GridBagConstraints gbc) {
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.add(resetButton);
        buttonPanel.add(Box.createHorizontalStrut(10));
        buttonPanel.add(saveButton);
        
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.gridx = 0;
        gbc.gridy++;
        gbc.anchor = GridBagConstraints.EAST;
        panel.add(buttonPanel, gbc);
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
        // Add theme change listener
        themeCombo.addActionListener(e -> {
            String selectedThemeClass = getSelectedThemeClass();
            if (selectedThemeClass != null) {
                ThemeManager.setTheme(selectedThemeClass);
            }
        });
        
        // Add save button listener
        saveButton.addActionListener(e -> {
            String selectedThemeClass = getSelectedThemeClass();
            if (selectedThemeClass != null) {
                // TODO: Save theme preference to configuration
                JOptionPane.showMessageDialog(this,
                    "Đã lưu cài đặt thành công!",
                    "Thông báo",
                    JOptionPane.INFORMATION_MESSAGE);
            }
        });
        
        // Add reset button listener
        resetButton.addActionListener(e -> {
            ThemeManager.initializeDefaultTheme();
            setTheme("com.formdev.flatlaf.FlatLightLaf");
            JOptionPane.showMessageDialog(this,
                "Đã khôi phục cài đặt mặc định!",
                "Thông báo",
                JOptionPane.INFORMATION_MESSAGE);
        });
    }
    
    public String getSelectedThemeClass() {
        ThemeItem selectedItem = (ThemeItem) themeCombo.getSelectedItem();
        return selectedItem != null ? selectedItem.className : null;
    }
    
    public void setTheme(String themeClass) {
        for (int i = 0; i < themeCombo.getItemCount(); i++) {
            ThemeItem item = themeCombo.getItemAt(i);
            if (item.className.equals(themeClass)) {
                themeCombo.setSelectedIndex(i);
                break;
            }
        }
    }
    
    public void addSaveListener(java.awt.event.ActionListener listener) {
        saveButton.addActionListener(listener);
    }
    
    public void addResetListener(java.awt.event.ActionListener listener) {
        resetButton.addActionListener(listener);
    }
    
    public void addThemeChangeListener(java.awt.event.ActionListener listener) {
        themeCombo.addActionListener(listener);
    }
} 