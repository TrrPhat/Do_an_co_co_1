package com.drivingapp.view.application.form;

import com.formdev.flatlaf.FlatClientProperties;
import com.drivingapp.model.Test;
import com.drivingapp.config.DatabaseConnection;

import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.util.*;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

public class FormTest extends JPanel {
    private final Test test;
    private JPanel questionPanel;
    private JPanel navigationPanel;
    private JLabel timerLabel;
    private JLabel questionNumberLabel;
    private ButtonGroup answerGroup;
    private List<JRadioButton> answerButtons;
    private JButton previousButton;
    private JButton nextButton;
    private JButton submitButton;
    private CardLayout cardLayout;
    private List<Map<String, Object>> questions;
    private int currentQuestionIndex = 0;
    private Timer timer;
    private int remainingSeconds;
    private Map<Integer, Integer> userAnswers; // questionId -> answerId
    private String licenseCode; // Để xác định loại bằng lái
    
    public FormTest(Test test) {
        this.test = test;
        this.userAnswers = new HashMap<>();
        this.questions = new ArrayList<>();
        initComponents();
        loadQuestions();
        setupTimer();
        // First question will be shown by default through CardLayout
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);

        // Header panel with title and timer
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(Color.WHITE);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        // Title in center
        JLabel titleLabel = new JLabel("BÀI THI SÁT HẠCH LÁI XE", SwingConstants.CENTER);
        titleLabel.putClientProperty(FlatClientProperties.STYLE, ""
                + "font:bold +4;"
                + "foreground:#1a237e");
        headerPanel.add(titleLabel, BorderLayout.CENTER);

        // Timer on right
        timerLabel = new JLabel("Thời gian còn lại: 19:42");
        timerLabel.putClientProperty(FlatClientProperties.STYLE, ""
                + "font:bold;"
                + "foreground:#f44336");
        headerPanel.add(timerLabel, BorderLayout.EAST);

        add(headerPanel, BorderLayout.NORTH);

        // Main content panel
        JPanel contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(Color.WHITE);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(0, 30, 20, 30));

        // Question panel with card layout
        cardLayout = new CardLayout();
        questionPanel = new JPanel(cardLayout);
        questionPanel.setBackground(Color.WHITE);
        
        // Add question panel to a scroll pane
        JScrollPane scrollPane = new JScrollPane(questionPanel);
        scrollPane.setBorder(null);
        scrollPane.setBackground(Color.WHITE);
        scrollPane.getViewport().setBackground(Color.WHITE);
        
        contentPanel.add(scrollPane, BorderLayout.CENTER);
        add(contentPanel, BorderLayout.CENTER);

        // Navigation panel at bottom
        navigationPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        navigationPanel.setBackground(Color.WHITE);
        navigationPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));

        previousButton = createNavigationButton("Câu Trước", new Color(42, 136, 207));
        nextButton = createNavigationButton("Câu Sau", new Color(42, 136, 207));
        submitButton = createNavigationButton("Kết thúc", new Color(239, 83, 80));

        navigationPanel.add(previousButton);
        navigationPanel.add(nextButton);
        navigationPanel.add(submitButton);
        
        add(navigationPanel, BorderLayout.SOUTH);

        // Add action listeners
        previousButton.addActionListener(e -> showPreviousQuestion());
        nextButton.addActionListener(e -> showNextQuestion());
        submitButton.addActionListener(e -> handleSubmit());
    }

    private JButton createNavigationButton(String text, Color color) {
        JButton button = new JButton(text);
        button.putClientProperty(FlatClientProperties.STYLE, ""
                + "background:" + String.format("#%02x%02x%02x", color.getRed(), color.getGreen(), color.getBlue()) + ";"
                + "foreground:#ffffff;"
                + "focusWidth:0;"
                + "borderWidth:0;"
                + "arc:8;"
                + "margin:8,24,8,24");
        return button;
    }

    private void loadQuestions() {
        try (Connection conn = DatabaseConnection.getDataSource().getConnection()) {
            // Lấy thông tin loại bằng lái
            String licenseQuery = "SELECT code FROM license_types WHERE id = ?";
            try (PreparedStatement stmt = conn.prepareStatement(licenseQuery)) {
                stmt.setInt(1, test.getLicenseTypeId());
                ResultSet rs = stmt.executeQuery();
                if (rs.next()) {
                    licenseCode = rs.getString("code");
                }
            }

            // Cấu hình phân bổ câu hỏi theo loại bằng lái
            Map<Integer, Integer> categoryQuestionCounts = getQuestionDistribution(licenseCode);

            // Đảm bảo có ít nhất 1 câu điểm liệt
            String criticalQuery = """
                SELECT q.*, c.name as category_name 
                FROM questions q 
                JOIN categories c ON q.category_id = c.id
                JOIN license_questions lq ON q.id = lq.question_id
                WHERE lq.license_type_id = ? AND q.is_critical = true
                ORDER BY RAND() LIMIT 1
            """;

            try (PreparedStatement stmt = conn.prepareStatement(criticalQuery)) {
                stmt.setInt(1, test.getLicenseTypeId());
                ResultSet rs = stmt.executeQuery();
                if (rs.next()) {
                    Map<String, Object> question = new HashMap<>();
                    question.put("id", rs.getInt("id"));
                    question.put("content", rs.getString("content"));
                    question.put("category_id", rs.getInt("category_id"));
                    question.put("category_name", rs.getString("category_name"));
                    question.put("is_critical", true);
                    question.put("image_path", rs.getString("image_path"));
                    questions.add(question);
                }
            }

            // Lấy câu hỏi theo danh mục (trừ câu điểm liệt đã lấy)
            String query = """
                SELECT q.*, c.name as category_name 
                FROM questions q 
                JOIN categories c ON q.category_id = c.id
                JOIN license_questions lq ON q.id = lq.question_id
                WHERE lq.license_type_id = ? 
                AND q.category_id = ? 
                AND q.is_critical = false
                ORDER BY RAND() 
                LIMIT ?
            """;

            try (PreparedStatement stmt = conn.prepareStatement(query)) {
                for (Map.Entry<Integer, Integer> entry : categoryQuestionCounts.entrySet()) {
                    stmt.setInt(1, test.getLicenseTypeId());
                    stmt.setInt(2, entry.getKey());
                    stmt.setInt(3, entry.getValue());
                    
                    ResultSet rs = stmt.executeQuery();
                    while (rs.next()) {
                        Map<String, Object> question = new HashMap<>();
                        question.put("id", rs.getInt("id"));
                        question.put("content", rs.getString("content"));
                        question.put("category_id", rs.getInt("category_id"));
                        question.put("category_name", rs.getString("category_name"));
                        question.put("is_critical", false);
                        question.put("image_path", rs.getString("image_path"));
                        questions.add(question);
                    }
                }
            }

            // Load answers for each question
            for (Map<String, Object> question : questions) {
                int questionId = (Integer) question.get("id");
                List<Map<String, Object>> answers = new ArrayList<>();
                
                String answerQuery = "SELECT * FROM answers WHERE question_id = ? ORDER BY order_num";
                try (PreparedStatement stmt = conn.prepareStatement(answerQuery)) {
                    stmt.setInt(1, questionId);
                    ResultSet rs = stmt.executeQuery();
                    while (rs.next()) {
                        Map<String, Object> answer = new HashMap<>();
                        answer.put("id", rs.getInt("id"));
                        answer.put("content", rs.getString("content"));
                        answer.put("is_correct", rs.getBoolean("is_correct"));
                        answers.add(answer);
                    }
                }
                question.put("answers", answers);
            }

            // Create question panels
            for (int i = 0; i < questions.size(); i++) {
                JPanel questionCard = createQuestionPanel(i);
                questionPanel.add(questionCard, String.valueOf(i));
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, 
                "Lỗi khi tải câu hỏi: " + e.getMessage(),
                "Lỗi",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private Map<Integer, Integer> getQuestionDistribution(String licenseCode) {
        Map<Integer, Integer> distribution = new HashMap<>();
        
        switch (licenseCode) {
            case "A1":
                // Tổng 25 câu (đã có 1 câu điểm liệt) = 24 câu còn lại
                distribution.put(1, 12); // Khái niệm và quy tắc: 12 câu
                distribution.put(2, 2);  // Văn hóa và đạo đức: 2 câu
                distribution.put(3, 2);  // Kỹ thuật lái xe: 2 câu
                distribution.put(4, 2);  // Cấu tạo và sửa chữa: 2 câu
                distribution.put(5, 3);  // Biển báo đường bộ: 3 câu
                distribution.put(6, 3);  // Sa hình: 3 câu
                break;
                
            case "A":
                // Tổng 25 câu (đã có 1 câu điểm liệt) = 24 câu còn lại
                distribution.put(1, 12); // Khái niệm và quy tắc: 12 câu
                distribution.put(2, 2);  // Văn hóa và đạo đức: 2 câu
                distribution.put(3, 2);  // Kỹ thuật lái xe: 2 câu
                distribution.put(4, 2);  // Cấu tạo và sửa chữa: 2 câu
                distribution.put(5, 3);  // Biển báo đường bộ: 3 câu
                distribution.put(6, 3);  // Sa hình: 3 câu
                break;
                
            case "B1":
            case "B":
                // Tổng 30 câu (đã có 1 câu điểm liệt) = 29 câu còn lại  
                distribution.put(1, 8);  // Khái niệm và quy tắc: 8 câu
                distribution.put(2, 1);  // Văn hóa và đạo đức: 1 câu
                distribution.put(3, 1);  // Kỹ thuật lái xe: 1 câu
                distribution.put(4, 1);  // Cấu tạo và sửa chữa: 1 câu
                distribution.put(5, 9);  // Biển báo đường bộ: 9 câu
                distribution.put(6, 9);  // Sa hình: 9 câu
                break;
                
            default:
                // Phân bổ mặc định cho các loại bằng khác (theo B1/B)
                distribution.put(1, 8);
                distribution.put(2, 1);
                distribution.put(3, 1);
                distribution.put(4, 1);
                distribution.put(5, 9);
                distribution.put(6, 9);
                break;
        }
        
        return distribution;
    }

    private int getMinCorrectAnswers(String licenseCode, int totalQuestions) {
        switch (licenseCode) {
            case "A1":
                return 21; // 21/25 câu
            case "A":
                return 23; // 23/25 câu
            case "B1":
            case "B":
                return 27; // 27/30 câu
            default:
                return 27; // Mặc định theo B1/B
        }
    }

    private JPanel createQuestionPanel(int index) {
        Map<String, Object> question = questions.get(index);
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));
        panel.setBackground(Color.WHITE);

        // Question number
        JLabel questionNumberLabel = new JLabel(String.format("Câu %d/%d", index + 1, questions.size()));
        questionNumberLabel.putClientProperty(FlatClientProperties.STYLE, ""
                + "font:bold;"
                + "foreground:#1a237e");
        questionNumberLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(questionNumberLabel);
        panel.add(Box.createVerticalStrut(30));

        // Question content
        JLabel contentLabel = new JLabel("<html><body style='width: 800px'>" + 
            question.get("content") + "</body></html>");
        contentLabel.putClientProperty(FlatClientProperties.STYLE, ""
                + "font:+1");
        contentLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(contentLabel);
        panel.add(Box.createVerticalStrut(30));

        // Question image if exists
        String imagePath = (String) question.get("image_path");
        if (imagePath != null && !imagePath.isEmpty()) {
            try {
                String resourcePath = "/images/" + imagePath;
                java.net.URL imageUrl = getClass().getResource(resourcePath);
                if (imageUrl != null) {
                    ImageIcon originalIcon = new ImageIcon(imageUrl);
                    
                    int maxWidth = 800;
                    int originalWidth = originalIcon.getIconWidth();
                    int originalHeight = originalIcon.getIconHeight();
                    
                    if (originalWidth > maxWidth) {
                        int newHeight = (maxWidth * originalHeight) / originalWidth;
                        Image scaledImage = originalIcon.getImage().getScaledInstance(maxWidth, newHeight, Image.SCALE_SMOOTH);
                        ImageIcon scaledIcon = new ImageIcon(scaledImage);
                        JLabel imageLabel = new JLabel(scaledIcon);
                        imageLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
                        panel.add(imageLabel);
                        panel.add(Box.createVerticalStrut(30));
                    } else {
                        JLabel imageLabel = new JLabel(originalIcon);
                        imageLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
                        panel.add(imageLabel);
                        panel.add(Box.createVerticalStrut(30));
                    }
                }
            } catch (Exception e) {
                System.err.println("Error loading image: " + imagePath);
                e.printStackTrace();
            }
        }

        // Answers panel
        JPanel answersPanel = new JPanel();
        answersPanel.setLayout(new BoxLayout(answersPanel, BoxLayout.Y_AXIS));
        answersPanel.setBackground(Color.WHITE);
        answersPanel.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 0));
        
        answerGroup = new ButtonGroup();
        answerButtons = new ArrayList<>();
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> answers = (List<Map<String, Object>>) question.get("answers");
        
        Integer questionId = (Integer) question.get("id");
        
        for (Map<String, Object> answer : answers) {
            JRadioButton radioButton = new JRadioButton(answer.get("content").toString());
            radioButton.putClientProperty(FlatClientProperties.STYLE, ""
                    + "font:+1;"
                    + "margin:8,0,8,0");
            radioButton.putClientProperty("answerId", answer.get("id"));
            radioButton.setBackground(Color.WHITE);
            
            radioButton.addActionListener(e -> {
                if (radioButton.isSelected()) {
                    userAnswers.put(questionId, (Integer) radioButton.getClientProperty("answerId"));
                }
            });
            
            answerGroup.add(radioButton);
            answerButtons.add(radioButton);
            answersPanel.add(radioButton);
            answersPanel.add(Box.createVerticalStrut(10));
        }

        panel.add(answersPanel);

        // If this question was answered before, select the previous answer
        if (userAnswers.containsKey(questionId)) {
            int previousAnswerId = userAnswers.get(questionId);
            for (JRadioButton button : answerButtons) {
                if ((Integer) button.getClientProperty("answerId") == previousAnswerId) {
                    button.setSelected(true);
                    break;
                }
            }
        }

        return panel;
    }

    private void setupTimer() {
        remainingSeconds = 20 * 60; // 20 phút cho tất cả loại bằng
        timer = new Timer();
        timer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                if (remainingSeconds > 0) {
                    remainingSeconds--;
                    updateTimerLabel();
                } else {
                    timer.cancel();
                    SwingUtilities.invokeLater(() -> handleSubmit());
                }
            }
        }, 0, 1000);
    }

    private void updateTimerLabel() {
        int minutes = remainingSeconds / 60;
        int seconds = remainingSeconds % 60;
        SwingUtilities.invokeLater(() -> 
            timerLabel.setText(String.format("Thời gian còn lại: %02d:%02d", minutes, seconds)));
    }

    private void showPreviousQuestion() {
        if (currentQuestionIndex > 0) {
            currentQuestionIndex--;
            cardLayout.show(questionPanel, String.valueOf(currentQuestionIndex));
            updateNavigationButtons();
        }
    }

    private void showNextQuestion() {
        if (currentQuestionIndex < questions.size() - 1) {
            currentQuestionIndex++;
            cardLayout.show(questionPanel, String.valueOf(currentQuestionIndex));
            updateNavigationButtons();
        }
    }

    private void updateNavigationButtons() {
        previousButton.setEnabled(currentQuestionIndex > 0);
        nextButton.setEnabled(currentQuestionIndex < questions.size() - 1);
    }

    private void handleSubmit() {
        // Save current answer before submitting
        saveCurrentAnswer();
        
        // Check if all questions are answered
        if (userAnswers.size() < questions.size()) {
            int option = JOptionPane.showConfirmDialog(this,
                "Bạn chưa trả lời hết các câu hỏi. Bạn có chắc muốn nộp bài?",
                "Xác nhận nộp bài",
                JOptionPane.YES_NO_OPTION);
            if (option != JOptionPane.YES_OPTION) {
                return;
            }
        }

        timer.cancel();
        submitTest();
    }

    private void submitTest() {
        try (Connection conn = DatabaseConnection.getDataSource().getConnection()) {
            conn.setAutoCommit(false); // Start transaction
            try {
                // Update test end time and status
                String updateTestQuery = """
                    UPDATE tests 
                    SET end_time = CURRENT_TIMESTAMP,
                        is_completed = true
                    WHERE id = ?
                """;
                
                try (PreparedStatement stmt = conn.prepareStatement(updateTestQuery)) {
                    stmt.setInt(1, test.getId());
                    stmt.executeUpdate();
                }

                // Insert test answers
                String insertAnswerQuery = """
                    INSERT INTO test_answers (test_id, question_id, answer_id, is_correct)
                    VALUES (?, ?, ?, (SELECT is_correct FROM answers WHERE id = ?))
                """;
                
                int correctAnswers = 0;
                boolean failedCritical = false;
                
                try (PreparedStatement stmt = conn.prepareStatement(insertAnswerQuery)) {
                    for (Map<String, Object> question : questions) {
                        Integer questionId = (Integer) question.get("id");
                        Integer answerId = userAnswers.get(questionId);
                        
                        if (answerId != null) {
                            stmt.setInt(1, test.getId());
                            stmt.setInt(2, questionId);
                            stmt.setInt(3, answerId);
                            stmt.setInt(4, answerId);
                            stmt.executeUpdate();
                            
                            // Check if answer is correct
                            @SuppressWarnings("unchecked")
                            List<Map<String, Object>> answers = (List<Map<String, Object>>) question.get("answers");
                            for (Map<String, Object> answer : answers) {
                                if ((Integer) answer.get("id") == answerId) {
                                    if ((Boolean) answer.get("is_correct")) {
                                        correctAnswers++;
                                    } else if ((Boolean) question.get("is_critical")) {
                                        failedCritical = true;
                                    }
                                    break;
                                }
                            }
                        }
                    }
                }

                // Calculate score and update test
                double score = (correctAnswers * 100.0) / questions.size();
                String status;
                if (failedCritical) {
                    status = "FAILED_CRITICAL";
                } else if (score >= 90.0) { // 27/30 = 90%
                    status = "PASSED";
                } else {
                    status = "FAILED";
                }

                String updateScoreQuery = """
                    UPDATE tests 
                    SET score = ?,
                        total_questions = ?,
                        correct_answers = ?,
                        status = ?
                    WHERE id = ?
                """;
                
                try (PreparedStatement stmt = conn.prepareStatement(updateScoreQuery)) {
                    stmt.setDouble(1, score);
                    stmt.setInt(2, questions.size());
                    stmt.setInt(3, correctAnswers);
                    stmt.setString(4, status);
                    stmt.setInt(5, test.getId());
                    stmt.executeUpdate();
                }

                // Update user stats
                String updateStatsQuery = """
                    UPDATE user_stats 
                    SET total_tests = total_tests + 1,
                        total_correct = total_correct + ?,
                        total_questions = total_questions + ?,
                        study_time_minutes = study_time_minutes + ?,
                        current_streak = CASE 
                            WHEN last_study_date = CURRENT_DATE - INTERVAL 1 DAY THEN current_streak + 1
                            WHEN last_study_date = CURRENT_DATE THEN current_streak
                            ELSE 1
                        END,
                        best_streak = GREATEST(
                            best_streak,
                            CASE 
                                WHEN last_study_date = CURRENT_DATE - INTERVAL 1 DAY THEN current_streak + 1
                                WHEN last_study_date = CURRENT_DATE THEN current_streak
                                ELSE 1
                            END
                        ),
                        last_study_date = CURRENT_DATE
                    WHERE user_id = (SELECT user_id FROM tests WHERE id = ?)
                """;

                try (PreparedStatement stmt = conn.prepareStatement(updateStatsQuery)) {
                    stmt.setInt(1, correctAnswers);
                    stmt.setInt(2, questions.size());
                    stmt.setInt(3, (20 * 60 - remainingSeconds) / 60); // Convert seconds to minutes
                    stmt.setInt(4, test.getId());
                    stmt.executeUpdate();
                }

                conn.commit(); // Commit all changes

                // Show result dialog
                String message = String.format("""
                    Kết quả thi:
                    - Số câu đúng: %d/%d
                    - Điểm số: %.1f
                    - Kết quả: %s
                    %s
                    """,
                    correctAnswers, questions.size(), score,
                    status.equals("PASSED") ? "ĐẠT" : "KHÔNG ĐẠT",
                    failedCritical ? "Bạn đã sai câu điểm liệt!" : "");

                JOptionPane.showMessageDialog(this, message, "Kết quả", JOptionPane.INFORMATION_MESSAGE);

            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                "Lỗi khi nộp bài thi: " + e.getMessage(),
                "Lỗi",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private void saveCurrentAnswer() {
        Map<String, Object> currentQuestion = questions.get(currentQuestionIndex);
        Integer questionId = (Integer) currentQuestion.get("id");
        
        for (JRadioButton button : answerButtons) {
            if (button.isSelected()) {
                userAnswers.put(questionId, (Integer) button.getClientProperty("answerId"));
                break;
            }
        }
    }

    public void cleanup() {
        if (timer != null) {
            timer.cancel();
        }
    }
}