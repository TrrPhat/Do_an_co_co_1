package com.drivingapp.view.application.form;

import com.formdev.flatlaf.FlatClientProperties;
import com.drivingapp.utils.UIUtils;
import com.drivingapp.service.DashboardService;
import com.drivingapp.model.UserStats;
import com.drivingapp.view.application.Application;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.*;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;


public class FormDashboard extends JPanel {
    private static final Logger LOGGER = Logger.getLogger(FormDashboard.class.getName());
    private static final int CACHE_DURATION_SECONDS = 30; // Cache thời gian 30 giây

    private final DashboardService dashboardService;
    private int currentUserId;

    // Cache fields
    private LocalDateTime lastCacheUpdate;
    private UserStats cachedStats;

    // Main panels
    private JPanel headerPanel;
    private JPanel statsOverviewPanel;
    private JPanel detailsPanel;
    private JPanel quickActionsPanel;

    // Stats labels
    private JLabel totalTestsLabel;
    private JLabel passRateLabel;
    private JLabel avgScoreLabel;
    private JLabel streakLabel;
    private JLabel studyTimeLabel;
    private JLabel bestStreakLabel;
    private JLabel licenseTypeLabel;

    // Progress bars
    private JProgressBar overallProgressBar;
    private JProgressBar weeklyProgressBar;

    // Charts (simple text-based for now)
    private JPanel chartPanel;
    private JPanel recentActivityPanel;

    public FormDashboard() {
        this.currentUserId = -1;
        this.dashboardService = new DashboardService();
        initComponents();
        loadUserStats();
    }

    public FormDashboard(int userId) {
        this.currentUserId = userId;
        this.dashboardService = new DashboardService();
        initComponents();
        loadUserStats();
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(15, 15, 15, 15));
        setBackground(new Color(248, 249, 250));

        // Header với welcome message và refresh button
        createHeaderPanel();
        add(headerPanel, BorderLayout.NORTH);

        // Main content với 3 sections
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setOpaque(false);

        // Left: Stats overview (compact)
        createStatsOverviewPanel();
        mainPanel.add(statsOverviewPanel, BorderLayout.WEST);

        // Center: Progress và performance details
        createDetailsPanel();
        mainPanel.add(detailsPanel, BorderLayout.CENTER);

        // Right: Quick actions
        createQuickActionsPanel();
        mainPanel.add(quickActionsPanel, BorderLayout.EAST);

        add(mainPanel, BorderLayout.CENTER);
    }

    private void createHeaderPanel() {
        headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);

        // Title in center
        JLabel titleLabel = new JLabel("BẢNG ĐIỀU KHIỂN", SwingConstants.CENTER);
        titleLabel.putClientProperty(FlatClientProperties.STYLE, ""
                + "font:bold +4;"
                + "foreground:#1a237e");
        headerPanel.add(titleLabel, BorderLayout.CENTER);

        // Timer on right
        JLabel lastUpdateLabel = new JLabel("Cập nhật lần cuối: " + UIUtils.getCurrentTimeString());
        lastUpdateLabel.putClientProperty(FlatClientProperties.STYLE, ""
                + "font:bold;"
                + "foreground:#1a237e");
        headerPanel.add(lastUpdateLabel, BorderLayout.EAST);

        // Welcome message
        JLabel welcomeLabel = new JLabel("Chào mừng trở lại! ");
        welcomeLabel.putClientProperty(FlatClientProperties.STYLE, "font: bold +8");
        welcomeLabel.setForeground(new Color(51, 51, 51));

        // Subtitle với thời gian
        JLabel subtitleLabel = new JLabel("Hôm nay là ngày tuyệt vời để học!");
        subtitleLabel.putClientProperty(FlatClientProperties.STYLE, "font: +2");
        subtitleLabel.setForeground(new Color(102, 102, 102));

        JPanel leftPanel = new JPanel();
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setOpaque(false);
        leftPanel.add(welcomeLabel);
        leftPanel.add(Box.createVerticalStrut(3));
        leftPanel.add(subtitleLabel);

        // Refresh button
        JButton refreshBtn = new JButton(" Làm mới");
        refreshBtn.putClientProperty(FlatClientProperties.STYLE, "buttonType: borderless");
        refreshBtn.addActionListener(e -> loadUserStats());

        headerPanel.add(leftPanel, BorderLayout.WEST);
        headerPanel.add(refreshBtn, BorderLayout.EAST);
        headerPanel.setBorder(new EmptyBorder(0, 0, 15, 0));
    }

    private void createStatsOverviewPanel() {
        statsOverviewPanel = new JPanel();
        statsOverviewPanel.setLayout(new BoxLayout(statsOverviewPanel, BoxLayout.Y_AXIS));
        statsOverviewPanel.setPreferredSize(new Dimension(200, 0));
        statsOverviewPanel.setBackground(Color.WHITE);
        statsOverviewPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(230, 230, 230), 1),
                new EmptyBorder(15, 15, 15, 15)
        ));

        // Title
        JLabel titleLabel = new JLabel("Tổng quan học tập");
        titleLabel.putClientProperty(FlatClientProperties.STYLE, "font: bold +4");
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        statsOverviewPanel.add(titleLabel);
        statsOverviewPanel.add(Box.createVerticalStrut(15));

        // Compact stats
        totalTestsLabel = createCompactStatLabel("", "Tổng số bài thi", "0");
        passRateLabel = createCompactStatLabel("", "Tỷ lệ đạt", "0%");
        avgScoreLabel = createCompactStatLabel("", "Điểm trung bình", "0");
        streakLabel = createCompactStatLabel("", "Ngày học liên tiếp", "0 ngày");
        studyTimeLabel = createCompactStatLabel("", "Thời gian học", "0 giờ");
        bestStreakLabel = createCompactStatLabel("", "Ngày học tốt nhất", "0 ngày");
        licenseTypeLabel = createCompactStatLabel("", "Loại giấy phép", "Chưa có");

        statsOverviewPanel.add(totalTestsLabel);
        statsOverviewPanel.add(Box.createVerticalStrut(10));
        statsOverviewPanel.add(passRateLabel);
        statsOverviewPanel.add(Box.createVerticalStrut(10));
        statsOverviewPanel.add(avgScoreLabel);
        statsOverviewPanel.add(Box.createVerticalStrut(10));
        statsOverviewPanel.add(streakLabel);
        statsOverviewPanel.add(Box.createVerticalStrut(10));
        statsOverviewPanel.add(studyTimeLabel);
        statsOverviewPanel.add(Box.createVerticalStrut(10));
        statsOverviewPanel.add(bestStreakLabel);
        statsOverviewPanel.add(Box.createVerticalStrut(10));
        statsOverviewPanel.add(licenseTypeLabel);
    }

    private void createDetailsPanel() {
        detailsPanel = new JPanel(new BorderLayout(10, 10));
        detailsPanel.setBackground(Color.WHITE);
        detailsPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(230, 230, 230), 1),
                new EmptyBorder(15, 15, 15, 15)
        ));

        // Progress section
        JPanel progressPanel = new JPanel();
        progressPanel.setLayout(new BoxLayout(progressPanel, BoxLayout.Y_AXIS));
        progressPanel.setOpaque(false);

        JLabel progressTitle = new JLabel("Tiến độ học tập của bạn");
        progressTitle.putClientProperty(FlatClientProperties.STYLE, "font: bold +4");
        progressTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Overall progress
        JLabel overallLabel = new JLabel("Tiến độ tổng thể:");
        overallLabel.putClientProperty(FlatClientProperties.STYLE, "font: +1");
        overallProgressBar = new JProgressBar(0, 100);
        overallProgressBar.setStringPainted(true);
        overallProgressBar.setString("0%");
        overallProgressBar.setPreferredSize(new Dimension(0, 25));

        // Weekly progress
        JLabel weeklyLabel = new JLabel("Tiến độ tuần này:");
        weeklyLabel.putClientProperty(FlatClientProperties.STYLE, "font: +1");
        weeklyProgressBar = new JProgressBar(0, 7);
        weeklyProgressBar.setStringPainted(true);
        weeklyProgressBar.setString("0/7 ngày");
        weeklyProgressBar.setPreferredSize(new Dimension(0, 25));

        progressPanel.add(progressTitle);
        progressPanel.add(Box.createVerticalStrut(15));
        progressPanel.add(overallLabel);
        progressPanel.add(Box.createVerticalStrut(5));
        progressPanel.add(overallProgressBar);
        progressPanel.add(Box.createVerticalStrut(15));
        progressPanel.add(weeklyLabel);
        progressPanel.add(Box.createVerticalStrut(5));
        progressPanel.add(weeklyProgressBar);

        detailsPanel.add(progressPanel, BorderLayout.NORTH);

        // Recent activity
        createRecentActivityPanel();
    }

    private void createRecentActivityPanel() {
        JPanel activityPanel = new JPanel();
        activityPanel.setLayout(new BoxLayout(activityPanel, BoxLayout.Y_AXIS));
        activityPanel.setOpaque(false);
        activityPanel.setBorder(new EmptyBorder(20, 0, 0, 0));

        JLabel activityTitle = new JLabel("Hoạt động gần đây");
        activityTitle.putClientProperty(FlatClientProperties.STYLE, "font: bold +4");
        activityTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Activity list from database
        JPanel activityList = new JPanel();
        activityList.setLayout(new BoxLayout(activityList, BoxLayout.Y_AXIS));
        activityList.setOpaque(false);

        try (Connection conn = dashboardService.getConnection()) {
            String query = "SELECT t.start_time, t.status, t.score, t.correct_answers, " +
                    "t.total_questions, lt.name as license_name " +
                    "FROM tests t " +
                    "JOIN license_types lt ON t.license_type_id = lt.id " +
                    "WHERE t.user_id = ? AND t.is_completed = true " +
                    "ORDER BY t.start_time DESC LIMIT 3";

            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, currentUserId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                String status = rs.getString("status");
                String licenseName = rs.getString("license_name");
                Timestamp startTime = rs.getTimestamp("start_time");
                double score = rs.getDouble("score");
                int correctAnswers = rs.getInt("correct_answers");
                int totalQuestions = rs.getInt("total_questions");

                String activityText;
                String timeAgo = UIUtils.getTimeAgo(startTime.toLocalDateTime());

                if ("PASSED".equals(status)) {
                    activityText = String.format("Đạt bài thi %s (%.1f điểm)", licenseName, score);
                } else if ("FAILED".equals(status)) {
                    activityText = String.format("Chưa đạt bài thi %s (%d/%d câu)",
                            licenseName, correctAnswers, totalQuestions);
                } else if ("FAILED_CRITICAL".equals(status)) {
                    activityText = String.format("Trượt điểm liệt bài thi %s", licenseName);
                } else {
                    activityText = String.format("Hoàn thành bài thi %s", licenseName);
                }

                activityList.add(createActivityItem("", activityText, timeAgo));
            }

        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Không thể tải hoạt động gần đây", e);
            // Thêm thông báo mặc định nếu không tải được dữ liệu
            activityList.add(createActivityItem("", "Không có hoạt động nào", ""));
        }

        activityPanel.add(activityTitle);
        activityPanel.add(Box.createVerticalStrut(10));
        activityPanel.add(activityList);

        detailsPanel.add(activityPanel, BorderLayout.CENTER);
    }

    private void createQuickActionsPanel() {
        quickActionsPanel = new JPanel();
        quickActionsPanel.setLayout(new BoxLayout(quickActionsPanel, BoxLayout.Y_AXIS));
        quickActionsPanel.setPreferredSize(new Dimension(180, 0));
        quickActionsPanel.setBackground(Color.WHITE);
        quickActionsPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(230, 230, 230), 1),
                new EmptyBorder(15, 15, 15, 15)
        ));

        JLabel actionTitle = new JLabel("Thao tác nhanh");
        actionTitle.putClientProperty(FlatClientProperties.STYLE, "font: bold +4");
        actionTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        quickActionsPanel.add(actionTitle);
        quickActionsPanel.add(Box.createVerticalStrut(15));

        // Action buttons
        JButton startTestBtn = createActionButton(" Bắt đầu thi", new Color(52, 152, 219));
        JButton reviewBtn = createActionButton(" Ôn tập", new Color(46, 204, 113));
        JButton statsBtn = createActionButton(" Xem chi tiết", new Color(155, 89, 182));
        JButton settingsBtn = createActionButton(" Cài đặt", new Color(149, 165, 166));

        // Add action listeners for navigation
        startTestBtn.addActionListener(e -> Application.showForm(new FormMockTest()));
        reviewBtn.addActionListener(e -> {
            try {
                Application.showForm(new FormAllQuestions());
            } catch (SQLException ex) {
                throw new RuntimeException(ex);
            }
        });
        statsBtn.addActionListener(e -> {
            try {
                Application.showForm(new FormTestHistory());
            } catch (SQLException ex) {
                throw new RuntimeException(ex);
            }
        });
        settingsBtn.addActionListener(e -> Application.showForm(new FormSettings()));

        quickActionsPanel.add(startTestBtn);
        quickActionsPanel.add(Box.createVerticalStrut(10));
        quickActionsPanel.add(reviewBtn);
        quickActionsPanel.add(Box.createVerticalStrut(10));
        quickActionsPanel.add(statsBtn);
        quickActionsPanel.add(Box.createVerticalStrut(10));
        quickActionsPanel.add(settingsBtn);

        // Tips section
        quickActionsPanel.add(Box.createVerticalStrut(20));
        createTipsSection();
    }

    private JLabel createCompactStatLabel(String icon, String title, String value) {
        JPanel container = new JPanel(new BorderLayout(8, 0));
        container.setOpaque(false);
        container.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));

        JLabel iconLabel = new JLabel(icon);
        iconLabel.putClientProperty(FlatClientProperties.STYLE, "font: +2");

        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setOpaque(false);

        JLabel titleLabel = new JLabel(title);
        titleLabel.putClientProperty(FlatClientProperties.STYLE, "font: -1");
        titleLabel.setForeground(new Color(102, 102, 102));

        JLabel valueLabel = new JLabel(value);
        valueLabel.putClientProperty(FlatClientProperties.STYLE, "font: bold +2");

        textPanel.add(titleLabel);
        textPanel.add(valueLabel);

        container.add(iconLabel, BorderLayout.WEST);
        container.add(textPanel, BorderLayout.CENTER);

        // Return the value label for updating
        return valueLabel;
    }

    private JPanel createActivityItem(String icon, String activity, String time) {
        JPanel item = new JPanel(new BorderLayout(8, 0));
        item.setOpaque(false);
        item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        item.setBorder(new EmptyBorder(5, 0, 5, 0));

        JLabel iconLabel = new JLabel(icon);

        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setOpaque(false);

        JLabel activityLabel = new JLabel(activity);
        activityLabel.putClientProperty(FlatClientProperties.STYLE, "font: +1");

        JLabel timeLabel = new JLabel(time);
        timeLabel.putClientProperty(FlatClientProperties.STYLE, "font: -1");
        timeLabel.setForeground(new Color(136, 136, 136));

        textPanel.add(activityLabel);
        textPanel.add(timeLabel);

        item.add(iconLabel, BorderLayout.WEST);
        item.add(textPanel, BorderLayout.CENTER);

        return item;
    }

    private JButton createActionButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.putClientProperty(FlatClientProperties.STYLE, "font: bold");

        // Hover effect
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(bgColor.darker());
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(bgColor);
            }
        });

        return button;
    }

    private void createTipsSection() {
        JPanel tipsPanel = new JPanel();
        tipsPanel.setLayout(new BoxLayout(tipsPanel, BoxLayout.Y_AXIS));
        tipsPanel.setOpaque(false);
        tipsPanel.setBackground(new Color(255, 249, 196));
        tipsPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(255, 235, 59), 1),
                new EmptyBorder(10, 10, 10, 10)
        ));

        JLabel tipsTitle = new JLabel(" Lời khuyên");
        tipsTitle.putClientProperty(FlatClientProperties.STYLE, "font: bold +1");
        tipsTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel tipsContent = new JLabel("<html><div style='text-align: center; font-size: 11px;'>" +
                "Học tập đều đặn mỗi ngày<br/>sẽ giúp bạn ghi nhớ tốt hơn!</div></html>");
        tipsContent.setAlignmentX(Component.CENTER_ALIGNMENT);

        tipsPanel.add(tipsTitle);
        tipsPanel.add(Box.createVerticalStrut(5));
        tipsPanel.add(tipsContent);

        quickActionsPanel.add(tipsPanel);
    }

    private void loadUserStats() {
        if (currentUserId == -1) {
            if (Application.getCurrentUser() != null) {
                currentUserId = Application.getCurrentUser().getId();
            } else {
                JOptionPane.showMessageDialog(this,
                        "Vui lòng đăng nhập để xem thống kê",
                        "Thông báo",
                        JOptionPane.INFORMATION_MESSAGE);
                return;
            }
        }

        // Kiểm tra cache
        if (isCacheValid()) {
            updateUIFromCache();
            return;
        }

        try {
            // Load basic stats from user_stats table
            String statsQuery = "SELECT us.*, " +
                    "(SELECT GROUP_CONCAT(DISTINCT lt.name) " +
                    "FROM tests t " +
                    "JOIN license_types lt ON t.license_type_id = lt.id " +
                    "WHERE t.user_id = us.user_id) as license_types " +
                    "FROM user_stats us " +
                    "WHERE us.user_id = ?";

            String testStatusQuery = "SELECT status, COUNT(*) as count FROM tests WHERE user_id = ? GROUP BY status";

            String recentActivityQuery =
                    "SELECT t.id, t.start_time, t.end_time, t.status, t.score, " +
                            "lt.name as license_type, " +
                            "t.correct_answers, t.total_questions " +
                            "FROM tests t " +
                            "JOIN license_types lt ON t.license_type_id = lt.id " +
                            "WHERE t.user_id = ? " +
                            "ORDER BY t.start_time DESC LIMIT 5";

            try (Connection conn = dashboardService.getConnection();
                 PreparedStatement statsStmt = conn.prepareStatement(statsQuery);
                 PreparedStatement testStatusStmt = conn.prepareStatement(testStatusQuery);
                 PreparedStatement activityStmt = conn.prepareStatement(recentActivityQuery)) {

                // Get basic stats
                statsStmt.setInt(1, currentUserId);
                ResultSet statsRs = statsStmt.executeQuery();

                UserStats stats = new UserStats(currentUserId);

                if (statsRs.next()) {
                    stats.setTotalTests(statsRs.getInt("total_tests"));
                    stats.setTotalCorrect(statsRs.getInt("total_correct"));
                    stats.setTotalQuestions(statsRs.getInt("total_questions"));
                    stats.setCurrentStreak(statsRs.getInt("current_streak"));
                    stats.setBestStreak(statsRs.getInt("best_streak"));
                    stats.setStudyTimeMinutes(statsRs.getInt("study_time_minutes"));
                    stats.setLastStudyDate(statsRs.getDate("last_study_date") != null ?
                            statsRs.getDate("last_study_date").toLocalDate() : null);
                    String licenseTypes = statsRs.getString("license_types");
                    stats.setLicenseType(licenseTypes != null ? licenseTypes : "Chưa có");
                }

                // Get test status counts
                testStatusStmt.setInt(1, currentUserId);
                ResultSet testStatusRs = testStatusStmt.executeQuery();

                int passedCount = 0;
                int failedCount = 0;

                while (testStatusRs.next()) {
                    String status = testStatusRs.getString("status");
                    int count = testStatusRs.getInt("count");

                    if ("PASSED".equals(status)) {
                        stats.setPassedTests(count);
                        passedCount = count;
                    } else if ("FAILED".equals(status) || "FAILED_CRITICAL".equals(status)) {
                        stats.setFailedTests(count);
                        failedCount += count;
                    }
                }

                // Get recent activities
                activityStmt.setInt(1, currentUserId);
                ResultSet activityRs = activityStmt.executeQuery();
                List<RecentActivity> activities = new ArrayList<>();

                while (activityRs.next()) {
                    String status = activityRs.getString("status");
                    String activityText;

                    if ("PASSED".equals(status)) {
                        activityText = String.format("Đạt bài thi %s (%.1f điểm)",
                                activityRs.getString("license_type"),
                                activityRs.getDouble("score"));
                    } else if ("FAILED".equals(status)) {
                        activityText = String.format("Chưa đạt bài thi %s (%d/%d câu)",
                                activityRs.getString("license_type"),
                                activityRs.getInt("correct_answers"),
                                activityRs.getInt("total_questions"));
                    } else if ("FAILED_CRITICAL".equals(status)) {
                        activityText = String.format("Trượt điểm liệt bài thi %s",
                                activityRs.getString("license_type"));
                    } else {
                        activityText = String.format("Đang làm bài thi %s",
                                activityRs.getString("license_type"));
                    }

                    RecentActivity activity = new RecentActivity(
                            activityRs.getTimestamp("start_time").toLocalDateTime(),
                            activityText,
                            activityRs.getString("license_type")
                    );
                    activities.add(activity);
                }

                // Update cache
                cachedStats = stats;
                lastCacheUpdate = LocalDateTime.now();

                // Update UI
                updateUIFromStats(stats, activities);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Lỗi khi tải thống kê người dùng", e);
            JOptionPane.showMessageDialog(this,
                    "Không thể tải thống kê: " + e.getMessage(),
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private boolean isCacheValid() {
        return lastCacheUpdate != null &&
                cachedStats != null &&
                ChronoUnit.SECONDS.between(lastCacheUpdate, LocalDateTime.now()) < CACHE_DURATION_SECONDS;
    }

    private void updateUIFromCache() {
        if (cachedStats == null) return;
        updateUIFromStats(cachedStats, null);
    }

    private void updateUIFromStats(UserStats stats, List<RecentActivity> activities) {
        // Update labels
        totalTestsLabel.setText(String.format("%d bài", stats.getTotalTests()));

        double passRate = stats.getTotalTests() > 0 ?
                (stats.getPassedTests() * 100.0 / stats.getTotalTests()) : 0;
        passRateLabel.setText(String.format("%.1f%%", passRate));

        double avgScore = stats.getTotalQuestions() > 0 ?
                (stats.getTotalCorrect() * 100.0 / stats.getTotalQuestions()) : 0;
        avgScoreLabel.setText(String.format("%.1f điểm", avgScore));

        streakLabel.setText(String.format("%d ngày", stats.getCurrentStreak()));
        studyTimeLabel.setText(String.format("%d giờ", stats.getStudyTimeMinutes() / 60));
        bestStreakLabel.setText(String.format("%d ngày", stats.getBestStreak()));
        licenseTypeLabel.setText(stats.getLicenseType());

        // Update progress bars
        overallProgressBar.setValue((int) avgScore);
        overallProgressBar.setString(String.format("%.1f%%", avgScore));

        int weeklyProgress = Math.min(stats.getCurrentStreak(), 7);
        weeklyProgressBar.setValue(weeklyProgress);
        weeklyProgressBar.setString(weeklyProgress + "/7 ngày");

        // Update recent activities if available
        if (activities != null && !activities.isEmpty()) {
            updateRecentActivities(activities);
        }
    }

    private void updateRecentActivities(List<RecentActivity> activities) {
        if (recentActivityPanel == null) return;

        recentActivityPanel.removeAll();

        for (RecentActivity activity : activities) {
            String statusText = switch (activity.status()) {
                case "PASSED" -> "Đã hoàn thành bài thi %s";
                case "FAILED" -> "Chưa đạt bài thi %s";
                case "FAILED_CRITICAL" -> "Trượt điểm liệt bài thi %s";
                default -> "Đang làm bài thi %s";
            };

            String timeAgo = UIUtils.getTimeAgo(activity.timestamp());
            recentActivityPanel.add(
                    createActivityItem("",
                            String.format(statusText, activity.licenseType()),
                            timeAgo)
            );
        }

        recentActivityPanel.revalidate();
        recentActivityPanel.repaint();
    }

    private record RecentActivity(LocalDateTime timestamp, String status, String licenseType) {
    }
}