package com.drivingapp.view.application.form;

import com.formdev.flatlaf.FlatClientProperties;
import com.drivingapp.model.LicenseTypeItem;
import com.drivingapp.model.Test;
import com.drivingapp.model.TestStatus;
import com.drivingapp.config.DatabaseConnection;
import com.drivingapp.view.application.Application;
import com.drivingapp.model.User;
import com.drivingapp.service.UserService;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.sql.*;
import java.util.List;

public class FormMockTest extends JPanel {
    private final UserService userService;
    
    private JPanel headerPanel;
    private JPanel contentPanel;
    private JLabel titleLabel;
    private JComboBox<LicenseTypeItem> licenseTypeCombo;
    private JButton startTestButton;
    private JButton quickStartButton;
    private Connection conn;
    private List<Test> testList;
    
    // Test configuration cards
    private JPanel testConfigPanel;
    private JLabel questionsLabel;
    private JLabel timeLabel;
    private JLabel passScoreLabel;
    private JLabel criticalLabel;
    private JProgressBar difficultyBar;
    
    // Statistics panel
    private JPanel statsPanel;
    private JLabel totalTestsLabel;
    private JLabel passRateLabel;
    private JLabel avgScoreLabel;
    
    public FormMockTest() {
        this.userService = new UserService();
        try {
            userService.updateDefaultUserPassword();
            conn = DatabaseConnection.getDataSource().getConnection();
            initComponents();
            setupLayout();
            loadLicenseTypes();
            loadTestConfiguration();
            loadUserStats();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                "Lỗi kết nối CSDL: " + e.getMessage(),
                "Lỗi",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private void initComponents() {
        // Header components
        headerPanel = new JPanel(new BorderLayout());
        titleLabel = new JLabel("Thi thử bằng lái xe");
        titleLabel.putClientProperty(FlatClientProperties.STYLE, "font:bold +4");
        
        // License type selector
        licenseTypeCombo = new JComboBox<>();
        licenseTypeCombo.putClientProperty(FlatClientProperties.STYLE, "arc:8");
        
        // Main content panel with modern card layout
        contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Test configuration card
        createTestConfigCard();
        
        // Statistics card
        createStatsCard();
        
        // Action buttons
        createActionButtons();
        
        // Header layout
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filterPanel.add(new JLabel("Chọn loại bằng:"));
        filterPanel.add(licenseTypeCombo);
        
        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(filterPanel, BorderLayout.EAST);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        // Add listeners
        licenseTypeCombo.addActionListener(e -> {
            try {
                loadTestConfiguration();
                loadUserStats();
            } catch (SQLException ex) {
                showError("Lỗi khi tải cấu hình: " + ex.getMessage());
            }
        });
    }

    private void createTestConfigCard() {
        testConfigPanel = new JPanel(new GridBagLayout());
        testConfigPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(100, 150, 200), 2, true),
            "Cấu hình bài thi",
            TitledBorder.LEFT,
            TitledBorder.TOP,
            new Font("Dialog", Font.BOLD, 14),
            new Color(50, 100, 150)
        ));
        testConfigPanel.setBackground(new Color(248, 251, 255));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 15, 10, 15);
        gbc.anchor = GridBagConstraints.WEST;
        
        // Questions info
        gbc.gridx = 0; gbc.gridy = 0;
        JLabel questionsIcon = new JLabel("📝");
        questionsIcon.setFont(new Font("Dialog", Font.PLAIN, 20));
        testConfigPanel.add(questionsIcon, gbc);
        
        gbc.gridx = 1;
        questionsLabel = new JLabel("25 câu hỏi");
        questionsLabel.setFont(new Font("Dialog", Font.BOLD, 16));
        testConfigPanel.add(questionsLabel, gbc);
        
        // Time info
        gbc.gridx = 2; gbc.gridy = 0;
        JLabel timeIcon = new JLabel("⏰");
        timeIcon.setFont(new Font("Dialog", Font.PLAIN, 20));
        testConfigPanel.add(timeIcon, gbc);
        
        gbc.gridx = 3;
        timeLabel = new JLabel("20 phút");
        timeLabel.setFont(new Font("Dialog", Font.BOLD, 16));
        testConfigPanel.add(timeLabel, gbc);
        
        // Pass score info
        gbc.gridx = 0; gbc.gridy = 1;
        JLabel passIcon = new JLabel("✅");
        passIcon.setFont(new Font("Dialog", Font.PLAIN, 20));
        testConfigPanel.add(passIcon, gbc);
        
        gbc.gridx = 1;
        passScoreLabel = new JLabel("Cần đúng 23/25");
        passScoreLabel.setFont(new Font("Dialog", Font.BOLD, 16));
        passScoreLabel.setForeground(new Color(34, 139, 34));
        testConfigPanel.add(passScoreLabel, gbc);
        
        // Critical questions
        gbc.gridx = 2; gbc.gridy = 1;
        JLabel criticalIcon = new JLabel("⚠️");
        criticalIcon.setFont(new Font("Dialog", Font.PLAIN, 20));
        testConfigPanel.add(criticalIcon, gbc);
        
        gbc.gridx = 3;
        criticalLabel = new JLabel("0 câu điểm liệt");
        criticalLabel.setFont(new Font("Dialog", Font.BOLD, 16));
        criticalLabel.setForeground(new Color(220, 20, 60));
        testConfigPanel.add(criticalLabel, gbc);
        
        // Difficulty indicator
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        JLabel diffLabel = new JLabel("Độ khó:");
        diffLabel.setFont(new Font("Dialog", Font.BOLD, 14));
        testConfigPanel.add(diffLabel, gbc);
        
        gbc.gridx = 2; gbc.gridwidth = 2; gbc.fill = GridBagConstraints.HORIZONTAL;
        difficultyBar = new JProgressBar(0, 100);
        difficultyBar.setValue(85); // A license is quite difficult
        difficultyBar.setStringPainted(true);
        difficultyBar.setString("Khó");
        difficultyBar.setForeground(new Color(255, 140, 0));
        testConfigPanel.add(difficultyBar, gbc);
    }

    private void createStatsCard() {
        statsPanel = new JPanel(new GridLayout(1, 3, 15, 0));
        statsPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(100, 200, 100), 2, true),
            "Thống kê của bạn",
            TitledBorder.LEFT,
            TitledBorder.TOP,
            new Font("Dialog", Font.BOLD, 14),
            new Color(50, 150, 50)
        ));
        statsPanel.setBackground(new Color(248, 255, 248));
        
        // Total tests
        JPanel totalPanel = createStatPanel("📊", "Tổng số lần thi", "0", new Color(70, 130, 180));
        totalTestsLabel = (JLabel) ((JPanel) totalPanel.getComponent(1)).getComponent(1);
        statsPanel.add(totalPanel);
        
        // Pass rate
        JPanel passPanel = createStatPanel("🎯", "Tỷ lệ đậu", "0%", new Color(34, 139, 34));
        passRateLabel = (JLabel) ((JPanel) passPanel.getComponent(1)).getComponent(1);
        statsPanel.add(passPanel);
        
        // Average score
        JPanel avgPanel = createStatPanel("⭐", "Điểm trung bình", "0/25", new Color(255, 140, 0));
        avgScoreLabel = (JLabel) ((JPanel) avgPanel.getComponent(1)).getComponent(1);
        statsPanel.add(avgPanel);
    }

    private JPanel createStatPanel(String icon, String title, String value, Color color) {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 10, 15, 10));
        panel.setBackground(Color.WHITE);
        
        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(new Font("Dialog", Font.PLAIN, 24));
        iconLabel.setHorizontalAlignment(SwingConstants.CENTER);
        
        JPanel textPanel = new JPanel(new BorderLayout());
        textPanel.setBackground(Color.WHITE);
        
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Dialog", Font.PLAIN, 12));
        titleLabel.setForeground(Color.GRAY);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        
        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Dialog", Font.BOLD, 18));
        valueLabel.setForeground(color);
        valueLabel.setHorizontalAlignment(SwingConstants.CENTER);
        
        textPanel.add(titleLabel, BorderLayout.NORTH);
        textPanel.add(valueLabel, BorderLayout.CENTER);
        
        panel.add(iconLabel, BorderLayout.WEST);
        panel.add(textPanel, BorderLayout.CENTER);
        
        return panel;
    }

    private void createActionButtons() {
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 20));
        
        // Quick start button (uses default settings)
        quickStartButton = new JButton("🚀 Thi nhanh");
        quickStartButton.setFont(new Font("Dialog", Font.BOLD, 16));
        quickStartButton.setPreferredSize(new Dimension(150, 50));
        quickStartButton.putClientProperty(FlatClientProperties.STYLE, 
            "arc:10;background:#4CAF50;foreground:#FFFFFF;focusedBackground:#45a049");
        
        // Custom start button
        startTestButton = new JButton("⚙️ Tùy chọn & Bắt đầu");
        startTestButton.setFont(new Font("Dialog", Font.BOLD, 16));
        startTestButton.setPreferredSize(new Dimension(200, 50));
        startTestButton.putClientProperty(FlatClientProperties.STYLE, 
            "arc:10;background:#2196F3;foreground:#FFFFFF;focusedBackground:#1976D2");
        
        buttonPanel.add(quickStartButton);
        buttonPanel.add(startTestButton);
        
        // Add action listeners
        quickStartButton.addActionListener(e -> quickStartTest());
        startTestButton.addActionListener(e -> showTestOptions());
        
        contentPanel.add(buttonPanel);
    }

    private void setupLayout() {
        setLayout(new BorderLayout());
        add(headerPanel, BorderLayout.NORTH);
        
        contentPanel.add(Box.createVerticalStrut(10));
        contentPanel.add(testConfigPanel);
        contentPanel.add(Box.createVerticalStrut(15));
        contentPanel.add(statsPanel);
        contentPanel.add(Box.createVerticalStrut(20));
        
        add(contentPanel, BorderLayout.CENTER);
    }

    private void loadLicenseTypes() throws SQLException {
        licenseTypeCombo.removeAllItems();
        
        String query = "SELECT id, code, name FROM license_types ORDER BY code";
        try (PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                int id = rs.getInt("id");
                String code = rs.getString("code");
                String name = rs.getString("name");
                licenseTypeCombo.addItem(new LicenseTypeItem(id, code, name));
            }
        }
    }
    
    private void loadTestConfiguration() throws SQLException {
        LicenseTypeItem selectedLicense = (LicenseTypeItem) licenseTypeCombo.getSelectedItem();
        if (selectedLicense == null) return;
        
        String query = """
            SELECT lt.code, lt.name,
                   (SELECT COUNT(*) FROM license_questions WHERE license_type_id = lt.id) as total_questions,
                   (SELECT COUNT(*) FROM license_questions lq 
                    JOIN questions q ON lq.question_id = q.id 
                    WHERE license_type_id = lt.id AND q.is_critical = true) as critical_questions
            FROM license_types lt
            WHERE lt.id = ?
        """;
        
        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, selectedLicense.getId());
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    String licenseCode = rs.getString("code");
                    int totalQuestions;
                    int minCorrectAnswers;
                    int difficultyLevel;
                    String timeLimit;
                    String distribution = "";
                    
                    switch (licenseCode) {
                        case "A1":
                            totalQuestions = 25;
                            minCorrectAnswers = 21;
                            difficultyLevel = 70;
                            timeLimit = "19 phút";
                            distribution = "<html>Phân bố 25 câu hỏi (từ 250 câu):<br/>" +
                                "- 08 câu quy định chung và quy tắc giao thông<br/>" +
                                "- 01 câu điểm liệt (tình huống mất an toàn)<br/>" +
                                "- 01 câu văn hóa giao thông<br/>" +
                                "- 01 câu kỹ thuật lái xe/cấu tạo<br/>" +
                                "- 08 câu báo hiệu đường bộ<br/>" +
                                "- 06 câu giải thế sa hình</html>";
                            break;
                        case "A":
                        case "B1":
                            totalQuestions = 25;
                            minCorrectAnswers = 23;
                            difficultyLevel = licenseCode.equals("A") ? 85 : 80;
                            timeLimit = "19 phút";
                            String questionPool = licenseCode.equals("A") ? "250" : "300";
                            distribution = "<html>Phân bố 25 câu hỏi (từ " + questionPool + " câu):<br/>" +
                                "- 08 câu quy định chung và quy tắc giao thông<br/>" +
                                "- 01 câu điểm liệt (tình huống mất an toàn)<br/>" +
                                "- 01 câu văn hóa giao thông<br/>" +
                                "- 01 câu kỹ thuật lái xe/cấu tạo<br/>" +
                                "- 08 câu báo hiệu đường bộ<br/>" +
                                "- 06 câu giải thế sa hình</html>";
                            break;
                        case "B":
                            totalQuestions = 30;
                            minCorrectAnswers = 27;
                            difficultyLevel = 90;
                            timeLimit = "20 phút";
                            distribution = "<html>Phân bố câu hỏi:<br/>" +
                                "- 08 câu quy định chung và quy tắc giao thông<br/>" +
                                "- 01 câu điểm liệt (tình huống mất an toàn)<br/>" +
                                "- 01 câu văn hóa và kỹ năng PCCC<br/>" +
                                "- 01 câu kỹ thuật lái xe<br/>" +
                                "- 01 câu cấu tạo và sửa chữa<br/>" +
                                "- 09 câu báo hiệu đường bộ<br/>" +
                                "- 09 câu giải thế sa hình</html>";
                            break;
                        default:
                            totalQuestions = rs.getInt("total_questions");
                            minCorrectAnswers = (int) Math.ceil(totalQuestions * 0.8);
                            difficultyLevel = 75;
                            timeLimit = "20 phút";
                            break;
                    }
                    
                    // Update UI
                    questionsLabel.setText(totalQuestions + " câu hỏi");
                    timeLabel.setText(timeLimit);
                    passScoreLabel.setText("Cần đúng " + minCorrectAnswers + "/" + totalQuestions);
                    criticalLabel.setText(rs.getInt("critical_questions") + " câu điểm liệt");
                    
                    if (!distribution.isEmpty()) {
                        questionsLabel.setToolTipText(distribution);
                    }
                    
                    // Update difficulty bar
                    difficultyBar.setValue(difficultyLevel);
                    String diffText = difficultyLevel >= 85 ? "Rất khó" : 
                                    difficultyLevel >= 70 ? "Khó" : 
                                    difficultyLevel >= 50 ? "Trung bình" : "Dễ";
                    difficultyBar.setString(diffText);
                    
                    Color diffColor = difficultyLevel >= 85 ? new Color(220, 20, 60) :
                                    difficultyLevel >= 70 ? new Color(255, 140, 0) :
                                    difficultyLevel >= 50 ? new Color(255, 215, 0) : new Color(34, 139, 34);
                    difficultyBar.setForeground(diffColor);
                }
            }
        }
    }
    
    private void loadUserStats() throws SQLException {
        User currentUser = Application.getCurrentUser();
        if (currentUser == null) return;
        
        LicenseTypeItem selectedLicense = (LicenseTypeItem) licenseTypeCombo.getSelectedItem();
        if (selectedLicense == null) return;
        
        String query = """
            SELECT 
                COUNT(*) as total_tests,
                COUNT(CASE WHEN status = 'PASSED' THEN 1 END) as passed_tests,
                AVG(CASE WHEN score IS NOT NULL THEN score ELSE 0 END) as avg_score
            FROM tests 
            WHERE user_id = ? AND license_type_id = ? AND status IN ('PASSED', 'FAILED')
        """;
        
        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, currentUser.getId());
            stmt.setInt(2, selectedLicense.getId());
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    int totalTests = rs.getInt("total_tests");
                    int passedTests = rs.getInt("passed_tests");
                    double avgScore = rs.getDouble("avg_score");
                    
                    totalTestsLabel.setText(String.valueOf(totalTests));
                    
                    if (totalTests > 0) {
                        int passRate = (int) ((double) passedTests / totalTests * 100);
                        passRateLabel.setText(passRate + "%");
                        avgScoreLabel.setText(String.format("%.1f", avgScore));
                    } else {
                        passRateLabel.setText("0%");
                        avgScoreLabel.setText("0");
                    }
                }
            }
        }
    }
    
    private void quickStartTest() {
        startTest();
    }
    
    private void showTestOptions() {
        // Could show a dialog with additional options like:
        // - Number of questions
        // - Time limit
        // - Question types
        // For now, just start the test
        startTest();
    }
    
    public Test getSelectedTestConfiguration() {
        LicenseTypeItem selectedLicense = (LicenseTypeItem) licenseTypeCombo.getSelectedItem();
        if (selectedLicense == null) return null;
        
        Test test = new Test();
        test.setLicenseTypeId(selectedLicense.getId());
        
        String licenseCode = selectedLicense.getCode();
        switch (licenseCode) {
            case "A1":
                test.setTotalQuestions(25);
                break;
            case "A":
                test.setTotalQuestions(25);
                break;
            case "B1":
            case "B":
                test.setTotalQuestions(30);
                break;
            default:
                test.setTotalQuestions(25);
                break;
        }
        
        test.setStatus(TestStatus.CREATED);
        return test;
    }
    
    private void startTest() {
        try {
            User currentUser = Application.getCurrentUser();
            if (currentUser == null) {
                showError("Vui lòng đăng nhập để làm bài thi");
                return;
            }

            Test test = getSelectedTestConfiguration();
            if (test != null) {
                LicenseTypeItem selectedLicense = (LicenseTypeItem) licenseTypeCombo.getSelectedItem();
                String licenseCode = selectedLicense.getCode();
                
                conn.setAutoCommit(false);
                try {
                    // First create the test
                    String createTestQuery = "INSERT INTO tests (user_id, license_type_id, total_questions, status) VALUES (?, ?, ?, 'IN_PROGRESS')";
                    PreparedStatement testStmt = conn.prepareStatement(createTestQuery, Statement.RETURN_GENERATED_KEYS);
                    testStmt.setInt(1, currentUser.getId());
                    testStmt.setInt(2, selectedLicense.getId());
                    testStmt.setInt(3, licenseCode.equals("B") ? 30 : 25);
                    testStmt.executeUpdate();

                    ResultSet rs = testStmt.getGeneratedKeys();
                    if (rs.next()) {
                        int testId = rs.getInt(1);
                        test.setId(testId);
                        test.setUserId(currentUser.getId());

                        // Select questions based on license type
                        String[] queries;
                        if ("B".equals(licenseCode)) {
                            queries = getBLicenseQueries();
                        } else {
                            queries = getOtherLicenseQueries(licenseCode);
                        }

                        // Insert questions for each category
                        String insertQuestionQuery = "INSERT INTO test_questions (test_id, question_id) VALUES (?, ?)";
                        PreparedStatement insertQuestionStmt = conn.prepareStatement(insertQuestionQuery);

                        for (String query : queries) {
                            PreparedStatement selectStmt = conn.prepareStatement(query);
                            selectStmt.setInt(1, selectedLicense.getId());
                            ResultSet questionRs = selectStmt.executeQuery();
                            
                            while (questionRs.next()) {
                                insertQuestionStmt.setInt(1, testId);
                                insertQuestionStmt.setInt(2, questionRs.getInt("id"));
                                insertQuestionStmt.executeUpdate();
                            }
                        }

                        // Create and show test form
                        FormTest testForm = new FormTest(test);
                        
                        Container parent = getParent();
                        if (parent != null) {
                            parent.remove(this);
                            parent.add(testForm);
                            parent.revalidate();
                            parent.repaint();
                        }
                    }
                    conn.commit();
                } catch (SQLException ex) {
                    conn.rollback();
                    throw ex;
                } finally {
                    conn.setAutoCommit(true);
                }
            }
        } catch (SQLException ex) {
            showError("Lỗi khi bắt đầu bài thi: " + ex.getMessage());
        }
    }
    
    private String[] getBLicenseQueries() {
        return new String[] {
            // 8 câu quy định chung
            """
            SELECT q.id FROM questions q 
            JOIN categories c ON q.category_id = c.id 
            JOIN license_questions lq ON q.id = lq.question_id 
            WHERE lq.license_type_id = ? 
            AND (c.name LIKE '%quy định%' OR c.name LIKE '%quy tắc%')
            ORDER BY RAND() LIMIT 9
            """,
            // 1 câu điểm liệt
            """
            SELECT q.id FROM questions q 
            JOIN license_questions lq ON q.id = lq.question_id 
            WHERE lq.license_type_id = ? AND q.is_critical = true
            ORDER BY RAND() LIMIT 1
            """,
            // 1 câu văn hóa và PCCC
            """
            SELECT q.id FROM questions q 
            JOIN categories c ON q.category_id = c.id 
            JOIN license_questions lq ON q.id = lq.question_id 
            WHERE lq.license_type_id = ? 
            AND (c.name LIKE '%văn hóa%' OR c.name LIKE '%PCCC%')
            ORDER BY RAND() LIMIT 1
            """,
            // 1 câu kỹ thuật lái
            """
            SELECT q.id FROM questions q 
            JOIN categories c ON q.category_id = c.id 
            JOIN license_questions lq ON q.id = lq.question_id 
            WHERE lq.license_type_id = ? 
            AND c.name LIKE '%kỹ thuật lái%'
            ORDER BY RAND() LIMIT 1
            """,
            // 1 câu cấu tạo
            """
            SELECT q.id FROM questions q 
            JOIN categories c ON q.category_id = c.id 
            JOIN license_questions lq ON q.id = lq.question_id 
            WHERE lq.license_type_id = ? 
            AND c.name LIKE '%cấu tạo%'
            ORDER BY RAND() LIMIT 1
            """,
            // 9 câu báo hiệu
            """
            SELECT q.id FROM questions q 
            JOIN categories c ON q.category_id = c.id 
            JOIN license_questions lq ON q.id = lq.question_id 
            WHERE lq.license_type_id = ? 
            AND c.name LIKE '%báo hiệu%'
            ORDER BY RAND() LIMIT 9
            """,
            // 9 câu sa hình
            """
            SELECT q.id FROM questions q 
            JOIN categories c ON q.category_id = c.id 
            JOIN license_questions lq ON q.id = lq.question_id 
            WHERE lq.license_type_id = ? 
            AND c.name LIKE '%sa hình%'
            ORDER BY RAND() LIMIT 9
            """
        };
    }

    private String[] getOtherLicenseQueries(String licenseCode) {
        // Xác định giới hạn câu hỏi dựa trên loại bằng
        int questionLimit = switch (licenseCode) {
            case "A1", "A" -> 250;
            case "B1" -> 300;
            default -> 600;
        };

        // Base query to get limited question pool
        String baseQuery = """
            WITH LimitedPool AS (
                SELECT q.* 
                FROM questions q 
                JOIN license_questions lq ON q.id = lq.question_id 
                WHERE lq.license_type_id = ?
                ORDER BY RAND()
                LIMIT %d
            )
        """.formatted(questionLimit);

        return new String[] {
            // 8 câu quy định chung
            baseQuery + """
            SELECT q.id FROM LimitedPool q
            JOIN categories c ON q.category_id = c.id
            WHERE (c.name LIKE '%quy định%' OR c.name LIKE '%quy tắc%')
            ORDER BY RAND() LIMIT 8
            """,
            // 1 câu điểm liệt
            baseQuery + """
            SELECT q.id FROM LimitedPool q
            WHERE q.is_critical = true
            ORDER BY RAND() LIMIT 1
            """,
            // 1 câu văn hóa giao thông
            baseQuery + """
            SELECT q.id FROM LimitedPool q
            JOIN categories c ON q.category_id = c.id
            WHERE c.name LIKE '%văn hóa%'
            ORDER BY RAND() LIMIT 1
            """,
            // 1 câu kỹ thuật lái xe hoặc cấu tạo
            baseQuery + """
            SELECT q.id FROM LimitedPool q
            JOIN categories c ON q.category_id = c.id
            WHERE (c.name LIKE '%kỹ thuật lái%' OR c.name LIKE '%cấu tạo%')
            ORDER BY RAND() LIMIT 1
            """,
            // 8 câu báo hiệu
            baseQuery + """
            SELECT q.id FROM LimitedPool q
            JOIN categories c ON q.category_id = c.id
            WHERE c.name LIKE '%báo hiệu%'
            ORDER BY RAND() LIMIT 8
            """,
            // 6 câu sa hình
            baseQuery + """
            SELECT q.id FROM LimitedPool q
            JOIN categories c ON q.category_id = c.id
            WHERE c.name LIKE '%sa hình%'
            ORDER BY RAND() LIMIT 6
            """
        };
    }
    
    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Lỗi", JOptionPane.ERROR_MESSAGE);
    }
    
    public void cleanup() {
        try {
            if (conn != null && !conn.isClosed()) {
                conn.close();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}