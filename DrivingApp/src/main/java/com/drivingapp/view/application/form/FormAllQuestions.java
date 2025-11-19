package com.drivingapp.view.application.form;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.FlatLightLaf;
import com.drivingapp.controller.QuestionController;
import com.drivingapp.model.Question;
import com.drivingapp.model.Category;
import com.drivingapp.model.LicenseType;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableColumnModel;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.sql.*;
import java.util.List;

public class FormAllQuestions extends JPanel {
    private final QuestionController questionController;
    private String selectedLicenseType = "B";
    private JTable questionTable;
    private JScrollPane scrollPane;
    private JPanel headerPanel;
    private JLabel titleLabel;
    private JComboBox<String> licenseTypeCombo;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private JButton refreshButton;
    private JLabel statusLabel;

    public FormAllQuestions() throws SQLException {
        this.questionController = new QuestionController();
        initComponents();
        setupLayout();
        loadQuestions();
    }

    private void initComponents() {
        headerPanel = new JPanel(new BorderLayout());
        titleLabel = new JLabel("");
        licenseTypeCombo = new JComboBox<>(new String[]{"Tất cả", "A1", "A", "B1", "B"});
        searchField = new JTextField(20);
        refreshButton = new JButton("Làm mới");
        statusLabel = new JLabel("");
        statusLabel.setForeground(Color.BLUE);

        String[] columns = {"ID", "Nội dung", "Danh mục", "Loại bằng", "Điểm liệt", "Giải thích"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int column) {
                if (column == 4) return Boolean.class;
                return String.class;
            }
        };

        questionTable = new JTable(tableModel);
        scrollPane = new JScrollPane(questionTable);

        titleLabel.putClientProperty(FlatClientProperties.STYLE, ""
                + "font:bold +4");
        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 18f));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        questionTable.setRowHeight(80);
        questionTable.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        
        MultiLineCellRenderer multiLineRenderer = new MultiLineCellRenderer();
        
        TableColumnModel columnModel = questionTable.getColumnModel();
        columnModel.getColumn(0).setPreferredWidth(50);
        columnModel.getColumn(0).setMaxWidth(60);
        columnModel.getColumn(1).setPreferredWidth(400);
        columnModel.getColumn(1).setCellRenderer(multiLineRenderer);
        columnModel.getColumn(2).setPreferredWidth(120);
        columnModel.getColumn(3).setPreferredWidth(80);
        columnModel.getColumn(3).setMaxWidth(90);
        columnModel.getColumn(4).setPreferredWidth(70);
        columnModel.getColumn(4).setMaxWidth(80);
        columnModel.getColumn(5).setPreferredWidth(350);
        columnModel.getColumn(5).setCellRenderer(multiLineRenderer);

        questionTable.setFont(new Font("SansSerif", Font.PLAIN, 12));
        questionTable.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        questionTable.getTableHeader().setPreferredSize(new Dimension(0, 35));
        questionTable.setGridColor(new Color(230, 230, 230));
        questionTable.setSelectionBackground(new Color(184, 207, 229));

        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 8));
        filterPanel.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 0));
        
        JLabel licenseLabel = new JLabel("Loại bằng:");
        licenseLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        filterPanel.add(licenseLabel);
        
        licenseTypeCombo.setPreferredSize(new Dimension(100, 30));
        filterPanel.add(licenseTypeCombo);
        
        filterPanel.add(Box.createHorizontalStrut(20));
        
        JLabel searchLabel = new JLabel("Tìm kiếm:");
        searchLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        filterPanel.add(searchLabel);
        
        searchField.setPreferredSize(new Dimension(200, 30));
        searchField.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Nhập từ khóa...");
        filterPanel.add(searchField);
        
        refreshButton.setPreferredSize(new Dimension(80, 30));
        filterPanel.add(refreshButton);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        statusLabel.setFont(new Font("SansSerif", Font.ITALIC, 11));
        bottomPanel.add(statusLabel);
        
        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(filterPanel, BorderLayout.CENTER);
        headerPanel.add(bottomPanel, BorderLayout.SOUTH);

        licenseTypeCombo.addActionListener(e -> loadQuestions());
        searchField.addActionListener(e -> loadQuestions());
        refreshButton.addActionListener(e -> loadQuestions());
    }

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

    private void setupLayout() {
        setLayout(new BorderLayout(0, 0));
        
        Dimension minSize = new Dimension(1000, 700);
        Dimension prefSize = new Dimension(1200, 850);
        setMinimumSize(minSize);
        setPreferredSize(prefSize);
        
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        headerPanel.setPreferredSize(new Dimension(1000, 130));
        add(headerPanel, BorderLayout.NORTH);

        scrollPane.setPreferredSize(new Dimension(1000, 600));
        scrollPane.setBorder(BorderFactory.createLoweredBevelBorder());
        add(scrollPane, BorderLayout.CENTER);
    }

    private void loadQuestions() {
        try {
            String selectedType = (String) licenseTypeCombo.getSelectedItem();
            String searchText = searchField.getText().trim();
            
            List<Question> questions = questionController.getAllQuestions(selectedType, searchText);
            
            DefaultTableModel model = (DefaultTableModel) questionTable.getModel();
            model.setRowCount(0);
            
            for (Question question : questions) {
                model.addRow(new Object[]{
                    question.getId(),
                    question.getContent(),
                    question.getCategoryName(),
                    question.getLicenseCode(),
                    question.isCritical(),
                    question.getExplanation()
                });
            }
            
            statusLabel.setText("Tổng số câu hỏi: " + questions.size());
            
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, 
                "Lỗi tải câu hỏi: " + e.getMessage(),
                "Lỗi",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    public String getSelectedLicenseType() {
        return (String) licenseTypeCombo.getSelectedItem();
    }

    public void addLicenseTypeChangeListener(ActionListener listener) {
        licenseTypeCombo.addActionListener(listener);
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(new FlatLightLaf());
        } catch (Exception e) {
            e.printStackTrace();
        }

        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Test FormAllQuestions - Driving App");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(1300, 900);
            frame.setLocationRelativeTo(null);

            FormAllQuestions formAllQuestions = null;
            try {
                formAllQuestions = new FormAllQuestions();
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
            frame.add(formAllQuestions);

            frame.addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosing(WindowEvent e) {
                    // Cleanup code if needed
                }
            });

            frame.setVisible(true);
        });
    }
}