package com.drivingapp.view.application.form;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.util.UIScale;
import net.miginfocom.swing.MigLayout;
import com.drivingapp.view.application.Application;
import com.drivingapp.model.User;
import com.drivingapp.service.UserService;
import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.sql.SQLException;
import java.net.URL;
import javax.imageio.ImageIO;
import java.io.IOException;

public class LoginForm extends JPanel {
    private JPanel loginPanel;
    private JPanel registerPanel;
    private CardLayout cardLayout;
    private JPanel mainPanel;
    private JPanel leftImagePanel;

    // Login components
    private JLabel lbTitle;
    private JLabel lbSubtitle;
    private JTextField txtUser;
    private JPasswordField txtPass;
    private JButton cmdLogin;
    private JButton cmdShowRegister;
    private JCheckBox chkRememberMe;
    private JLabel iconUser, iconPass;

    // Register components
    private JLabel lbRegisterTitle;
    private JLabel lbRegisterSubtitle;
    private JTextField txtRegUsername;
    private JTextField txtRegEmail;
    private JPasswordField txtRegPassword;
    private JPasswordField txtRegConfirmPassword;
    private JTextField txtRegFullName;
    private JTextField txtRegPhone;
    private JButton cmdRegister;
    private JButton cmdShowLogin;
    private JLabel iconRegUser, iconRegEmail, iconRegPhone, iconRegPass, iconRegConfirm, iconRegName;

    private final UserService userService;

    // Enhanced dimensions and colors
    private static final int TOTAL_WIDTH = 800;
    private static final int TOTAL_HEIGHT = 600;
    private static final int FORM_WIDTH = 400;
    private static final int IMAGE_WIDTH = 400;
    private static final Color PRIMARY_COLOR = new Color(52, 152, 219);
    private static final Color SUCCESS_COLOR = new Color(39, 174, 96);
    private static final Color ACCENT_COLOR = new Color(231, 76, 60);
    private static final Color TEXT_COLOR = new Color(44, 62, 80);
    private static final Color BACKGROUND_COLOR = new Color(236, 240, 245);

    public LoginForm() {
        userService = new UserService();
        initComponents();
        init();
    }

    private void init() {
        setLayout(new BorderLayout());
        setOpaque(false);
        setPreferredSize(new Dimension(TOTAL_WIDTH, TOTAL_HEIGHT));

        // Create main container with image on left and forms on right
        JPanel containerPanel = new JPanel(new BorderLayout());
        containerPanel.setOpaque(false);

        // Left panel with driving-related images
        createImagePanel();
        containerPanel.add(leftImagePanel, BorderLayout.WEST);

        // Right panel with forms
        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.setOpaque(false);
        rightPanel.setPreferredSize(new Dimension(FORM_WIDTH, TOTAL_HEIGHT));

        // Main panel with CardLayout for forms
        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        mainPanel.setOpaque(false);

        mainPanel.add(loginPanel, "login");
        mainPanel.add(registerPanel, "register");

        rightPanel.add(mainPanel, BorderLayout.CENTER);
        containerPanel.add(rightPanel, BorderLayout.CENTER);

        add(containerPanel, BorderLayout.CENTER);

        // Style components
        styleComponents();
    }

    private void createImagePanel() {
        leftImagePanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Gradient background
                GradientPaint gradient = new GradientPaint(
                        0, 0, PRIMARY_COLOR,
                        getWidth(), getHeight(), new Color(41, 128, 185)
                );
                g2.setPaint(gradient);
                g2.fillRect(0, 0, getWidth(), getHeight());

                // Draw driving-related graphics
                drawDrivingGraphics(g2);

                g2.dispose();
            }
        };
        leftImagePanel.setPreferredSize(new Dimension(IMAGE_WIDTH, TOTAL_HEIGHT));
        leftImagePanel.setLayout(new MigLayout("fill, insets 40", "[center]", "[center]"));

        // Add text overlay
        JPanel textOverlay = new JPanel(new MigLayout("fillx, wrap", "[center]", "[]20[]20[]"));
        textOverlay.setOpaque(false);

        JLabel appTitle = new JLabel("THI LÝ THUYẾT", SwingConstants.CENTER);
        appTitle.setFont(new Font("SansSerif", Font.BOLD, 28));
        appTitle.setForeground(Color.WHITE);

        JLabel appSubtitle = new JLabel("LÁI XE AN TOÀN", SwingConstants.CENTER);
        appSubtitle.setFont(new Font("SansSerif", Font.BOLD, 24));
        appSubtitle.setForeground(new Color(255, 255, 255, 200));

        JLabel appDescription = new JLabel("<html><center>Hệ thống học tập và thi<br>lý thuyết lái xe trực tuyến<br>chuẩn Bộ GTVT</center></html>", SwingConstants.CENTER);
        appDescription.setFont(new Font("SansSerif", Font.PLAIN, 14));
        appDescription.setForeground(new Color(255, 255, 255, 180));

        textOverlay.add(appTitle);
        textOverlay.add(appSubtitle);
        textOverlay.add(appDescription);

        leftImagePanel.add(textOverlay, "align center center");
    }

    private void drawDrivingGraphics(Graphics2D g2) {
        g2.setColor(new Color(255, 255, 255, 30));

        // Draw car silhouette
        int carX = 80;
        int carY = 200;

        // Car body
        g2.fillRoundRect(carX, carY, 160, 60, 15, 15);

        // Car windows
        g2.setColor(new Color(255, 255, 255, 20));
        g2.fillRoundRect(carX + 10, carY + 10, 70, 30, 8, 8);
        g2.fillRoundRect(carX + 90, carY + 10, 60, 30, 8, 8);

        // Wheels
        g2.setColor(new Color(255, 255, 255, 40));
        g2.fillOval(carX + 20, carY + 45, 25, 25);
        g2.fillOval(carX + 115, carY + 45, 25, 25);

        // Road lines
        g2.setColor(new Color(255, 255, 255, 25));
        g2.setStroke(new BasicStroke(3, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 0, new float[]{10, 10}, 0));
        g2.drawLine(50, 300, 350, 300);
        g2.drawLine(50, 320, 350, 320);

        // Traffic signs
        drawTrafficSign(g2, 300, 100, "50");

        // Steering wheel icon
        drawSteeringWheel(g2, 200, 400);
    }

    private void drawTrafficSign(Graphics2D g2, int x, int y, String text) {
        // Sign post
        g2.setColor(new Color(255, 255, 255, 40));
        g2.setStroke(new BasicStroke(4));
        g2.drawLine(x + 25, y + 50, x + 25, y + 100);

        // Sign circle
        g2.setColor(new Color(255, 255, 255, 60));
        g2.fillOval(x, y, 50, 50);
        g2.setColor(new Color(255, 255, 255, 80));
        g2.setStroke(new BasicStroke(3));
        g2.drawOval(x, y, 50, 50);

        // Sign text
        g2.setFont(new Font("SansSerif", Font.BOLD, 16));
        FontMetrics fm = g2.getFontMetrics();
        int textX = x + (50 - fm.stringWidth(text)) / 2;
        int textY = y + 25 + fm.getAscent() / 2;
        g2.drawString(text, textX, textY);
    }

    private void drawSteeringWheel(Graphics2D g2, int x, int y) {
        g2.setColor(new Color(255, 255, 255, 30));
        g2.setStroke(new BasicStroke(6));

        // Outer circle
        g2.drawOval(x, y, 60, 60);

        // Inner circle
        g2.drawOval(x + 20, y + 20, 20, 20);

        // Spokes
        g2.drawLine(x + 30, y + 10, x + 30, y + 20);
        g2.drawLine(x + 30, y + 40, x + 30, y + 50);
        g2.drawLine(x + 10, y + 30, x + 20, y + 30);
        g2.drawLine(x + 40, y + 30, x + 50, y + 30);
    }

    private ImageIcon createIcon(String iconName, int size) {
        try {
            // Create simple icons using graphics
            BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2 = img.createGraphics();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(PRIMARY_COLOR);

            switch (iconName) {
                case "user":
                    // User icon
                    g2.fillOval(size/2-6, 4, 12, 12);
                    g2.fillRoundRect(size/2-8, 14, 16, 10, 8, 8);
                    break;
                case "lock":
                    // Lock icon
                    g2.setStroke(new BasicStroke(2));
                    g2.drawRoundRect(6, 10, 12, 10, 4, 4);
                    g2.drawArc(8, 6, 8, 8, 0, 180);
                    g2.fillOval(11, 14, 2, 2);
                    break;
                case "email":
                    // Email icon
                    g2.drawRoundRect(4, 8, 16, 10, 2, 2);
                    g2.drawLine(4, 8, 12, 13);
                    g2.drawLine(12, 13, 20, 8);
                    break;
                case "phone":
                    // Phone icon
                    g2.fillRoundRect(8, 4, 8, 16, 4, 4);
                    g2.setColor(Color.WHITE);
                    g2.fillRoundRect(9, 6, 6, 1, 1, 1);
                    g2.fillRoundRect(10, 17, 4, 1, 1, 1);
                    break;
                case "id":
                    // ID card icon
                    g2.setColor(PRIMARY_COLOR);
                    g2.fillRoundRect(4, 8, 16, 10, 2, 2);
                    g2.setColor(Color.WHITE);
                    g2.fillOval(6, 10, 4, 4);
                    g2.fillRect(12, 11, 6, 1);
                    g2.fillRect(12, 13, 6, 1);
                    g2.fillRect(6, 16, 12, 1);
                    break;
            }

            g2.dispose();
            return new ImageIcon(img);
        } catch (Exception e) {
            return null;
        }
    }

    private void styleComponents() {
        // Login panel styles
        lbTitle.putClientProperty(FlatClientProperties.STYLE,
                "font:bold +10; foreground:" + colorToHex(PRIMARY_COLOR));
        lbSubtitle.putClientProperty(FlatClientProperties.STYLE,
                "font:+2; foreground:" + colorToHex(TEXT_COLOR));

        txtUser.putClientProperty(FlatClientProperties.STYLE,
                "arc:12; borderWidth:2; focusedBorderColor:" + colorToHex(PRIMARY_COLOR) + "; margin:0,0,0,35");
        txtPass.putClientProperty(FlatClientProperties.STYLE,
                "showRevealButton:true; showCapsLock:true; arc:12; borderWidth:2; " +
                        "focusedBorderColor:" + colorToHex(PRIMARY_COLOR) + "; margin:0,0,0,35");

        cmdLogin.putClientProperty(FlatClientProperties.STYLE,
                "arc:12; borderWidth:0; focusWidth:0; background:" + colorToHex(PRIMARY_COLOR) +
                        "; foreground:#FFFFFF; font:bold +3");

        cmdShowRegister.putClientProperty(FlatClientProperties.STYLE,
                "arc:10; borderWidth:2; borderColor:" + colorToHex(PRIMARY_COLOR) +
                        "; foreground:" + colorToHex(PRIMARY_COLOR) + "; font:+1; background:#FFFFFF");

        txtUser.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Tên đăng nhập hoặc Email");
        txtPass.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Mật khẩu");

        // Register panel styles
        lbRegisterTitle.putClientProperty(FlatClientProperties.STYLE,
                "font:bold +8; foreground:" + colorToHex(SUCCESS_COLOR));
        lbRegisterSubtitle.putClientProperty(FlatClientProperties.STYLE,
                "font:+1; foreground:" + colorToHex(TEXT_COLOR));

        // Style all register text fields with icons
        String textFieldStyle = "arc:10; borderWidth:2; focusedBorderColor:" + colorToHex(SUCCESS_COLOR) + "; margin:0,0,0,35";
        txtRegUsername.putClientProperty(FlatClientProperties.STYLE, textFieldStyle);
        txtRegEmail.putClientProperty(FlatClientProperties.STYLE, textFieldStyle);
        txtRegPassword.putClientProperty(FlatClientProperties.STYLE,
                textFieldStyle + "; showRevealButton:true");
        txtRegConfirmPassword.putClientProperty(FlatClientProperties.STYLE,
                textFieldStyle + "; showRevealButton:true");
        txtRegFullName.putClientProperty(FlatClientProperties.STYLE, textFieldStyle);
        txtRegPhone.putClientProperty(FlatClientProperties.STYLE, textFieldStyle);

        // Register button styles
        cmdRegister.putClientProperty(FlatClientProperties.STYLE,
                "arc:12; borderWidth:0; focusWidth:0; background:" + colorToHex(SUCCESS_COLOR) +
                        "; foreground:#FFFFFF; font:bold +2");

        cmdShowLogin.putClientProperty(FlatClientProperties.STYLE,
                "arc:10; borderWidth:2; borderColor:" + colorToHex(SUCCESS_COLOR) +
                        "; foreground:" + colorToHex(SUCCESS_COLOR) + "; font:+1; background:#FFFFFF");

        // Placeholder texts
        txtRegUsername.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Tên đăng nhập");
        txtRegEmail.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Địa chỉ email");
        txtRegPassword.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Mật khẩu");
        txtRegConfirmPassword.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Xác nhận mật khẩu");
        txtRegFullName.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Họ và tên");
        txtRegPhone.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Số điện thoại");

        // Remember me checkbox
        chkRememberMe.putClientProperty(FlatClientProperties.STYLE,
                "font:+1; foreground:" + colorToHex(TEXT_COLOR));
    }

    private String colorToHex(Color color) {
        return String.format("#%02x%02x%02x", color.getRed(), color.getGreen(), color.getBlue());
    }

    private void initComponents() {
        // Initialize login panel
        loginPanel = new JPanel(new MigLayout(
                "fillx, wrap, insets 60 50 60 50",
                "[fill, " + (FORM_WIDTH - 100) + "]",
                "[]20[]40[]15[]20[]15[]20[]25[]15[]30[]15[]"
        ));
        loginPanel.setOpaque(false);

        // Login components
        lbTitle = new JLabel("ĐĂNG NHẬP", SwingConstants.CENTER);
        lbSubtitle = new JLabel("Chào mừng bạn quay trở lại", SwingConstants.CENTER);

        // Create input panels with icons
        JPanel userPanel = createInputPanel();
        iconUser = new JLabel(createIcon("user", 20));
        txtUser = new JTextField();
        userPanel.add(iconUser, "w 30!, align center");
        userPanel.add(txtUser, "grow");

        JPanel passPanel = createInputPanel();
        iconPass = new JLabel(createIcon("lock", 20));
        txtPass = new JPasswordField();
        passPanel.add(iconPass, "w 30!, align center");
        passPanel.add(txtPass, "grow");

        chkRememberMe = new JCheckBox("Ghi nhớ đăng nhập");
        cmdLogin = new JButton("ĐĂNG NHẬP");
        cmdShowRegister = new JButton("Tạo tài khoản mới");

        // Set component heights
        txtUser.setPreferredSize(new Dimension(0, 45));
        txtPass.setPreferredSize(new Dimension(0, 45));
        cmdLogin.setPreferredSize(new Dimension(0, 50));
        cmdShowRegister.setPreferredSize(new Dimension(0, 45));

        // Add to login panel
        loginPanel.add(lbTitle, "align center");
        loginPanel.add(lbSubtitle, "align center");
        loginPanel.add(createStyledLabel("  Tên đăng nhập hoặc Email:"));
        loginPanel.add(userPanel, "height 45!");
        loginPanel.add(createStyledLabel("  Mật khẩu:"));
        loginPanel.add(passPanel, "height 45!");
        loginPanel.add(chkRememberMe, "align left");
        loginPanel.add(cmdLogin);
        loginPanel.add(createSeparator());
        loginPanel.add(cmdShowRegister);

        // Initialize register panel
        registerPanel = new JPanel(new MigLayout(
                "fillx, wrap, insets 40 50 40 50",
                "[fill, " + (FORM_WIDTH - 100) + "]",
                "[]15[]30[]10[]15[]10[]15[]10[]15[]10[]15[]10[]15[]10[]25[]15[]"
        ));
        registerPanel.setOpaque(false);

        // Register components
        lbRegisterTitle = new JLabel("ĐĂNG KÝ TÀI KHOẢN", SwingConstants.CENTER);
        lbRegisterSubtitle = new JLabel("Tạo tài khoản để bắt đầu học tập", SwingConstants.CENTER);

        // Create register input panels with icons
        JPanel regNamePanel = createInputPanel();
        iconRegName = new JLabel(createIcon("id", 20));
        txtRegFullName = new JTextField();
        regNamePanel.add(iconRegName, "w 30!, align center");
        regNamePanel.add(txtRegFullName, "grow");

        JPanel regUserPanel = createInputPanel();
        iconRegUser = new JLabel(createIcon("user", 20));
        txtRegUsername = new JTextField();
        regUserPanel.add(iconRegUser, "w 30!, align center");
        regUserPanel.add(txtRegUsername, "grow");

        JPanel regEmailPanel = createInputPanel();
        iconRegEmail = new JLabel(createIcon("email", 20));
        txtRegEmail = new JTextField();
        regEmailPanel.add(iconRegEmail, "w 30!, align center");
        regEmailPanel.add(txtRegEmail, "grow");

        JPanel regPhonePanel = createInputPanel();
        iconRegPhone = new JLabel(createIcon("phone", 20));
        txtRegPhone = new JTextField();
        regPhonePanel.add(iconRegPhone, "w 30!, align center");
        regPhonePanel.add(txtRegPhone, "grow");

        JPanel regPassPanel = createInputPanel();
        iconRegPass = new JLabel(createIcon("lock", 20));
        txtRegPassword = new JPasswordField();
        regPassPanel.add(iconRegPass, "w 30!, align center");
        regPassPanel.add(txtRegPassword, "grow");

        JPanel regConfirmPanel = createInputPanel();
        iconRegConfirm = new JLabel(createIcon("lock", 20));
        txtRegConfirmPassword = new JPasswordField();
        regConfirmPanel.add(iconRegConfirm, "w 30!, align center");
        regConfirmPanel.add(txtRegConfirmPassword, "grow");

        cmdRegister = new JButton("ĐĂNG KÝ");
        cmdShowLogin = new JButton("Quay lại đăng nhập");

        // Set component heights
        int fieldHeight = 40;
        txtRegFullName.setPreferredSize(new Dimension(0, fieldHeight));
        txtRegUsername.setPreferredSize(new Dimension(0, fieldHeight));
        txtRegEmail.setPreferredSize(new Dimension(0, fieldHeight));
        txtRegPhone.setPreferredSize(new Dimension(0, fieldHeight));
        txtRegPassword.setPreferredSize(new Dimension(0, fieldHeight));
        txtRegConfirmPassword.setPreferredSize(new Dimension(0, fieldHeight));
        cmdRegister.setPreferredSize(new Dimension(0, 50));
        cmdShowLogin.setPreferredSize(new Dimension(0, 45));

        // Add to register panel
        registerPanel.add(lbRegisterTitle, "align center");
        registerPanel.add(lbRegisterSubtitle, "align center");
        registerPanel.add(createStyledLabel("\tHọ và tên:"));
        registerPanel.add(regNamePanel, "height 40!");
        registerPanel.add(createStyledLabel("Tên đăng nhập:"));
        registerPanel.add(regUserPanel, "height 40!");
        registerPanel.add(createStyledLabel("Địa chỉ email:"));
        registerPanel.add(regEmailPanel, "height 40!");
        registerPanel.add(createStyledLabel("Số điện thoại:"));
        registerPanel.add(regPhonePanel, "height 40!");
        registerPanel.add(createStyledLabel("Mật khẩu:"));
        registerPanel.add(regPassPanel, "height 40!");
        registerPanel.add(createStyledLabel("Xác nhận mật khẩu:"));
        registerPanel.add(regConfirmPanel, "height 40!");
        registerPanel.add(cmdRegister);
        registerPanel.add(cmdShowLogin);

        // Add action listeners
        cmdLogin.addActionListener(e -> handleLogin());
        cmdRegister.addActionListener(e -> handleRegister());
        cmdShowRegister.addActionListener(e -> cardLayout.show(mainPanel, "register"));
        cmdShowLogin.addActionListener(e -> cardLayout.show(mainPanel, "login"));

        // Add Enter key support
        setupEnterKeySupport();
    }

    private JPanel createInputPanel() {
        JPanel panel = new JPanel(new MigLayout("fillx, insets 0", "[30!][grow]", "[center]"));
        panel.setOpaque(false);
        return panel;
    }

    private JLabel createStyledLabel(String text) {
        JLabel label = new JLabel(text);
        label.putClientProperty(FlatClientProperties.STYLE,
                "font:bold +1; foreground:" + colorToHex(TEXT_COLOR));
        return label;
    }

    private JPanel createSeparator() {
        JPanel separator = new JPanel();
        separator.setOpaque(false);
        separator.setPreferredSize(new Dimension(0, 1));
        return separator;
    }

    private void setupEnterKeySupport() {
        txtPass.addActionListener(e -> handleLogin());
        txtRegConfirmPassword.addActionListener(e -> handleRegister());
    }

    private void handleLogin() {
        String usernameOrEmail = txtUser.getText().trim();
        String password = new String(txtPass.getPassword());

        if (usernameOrEmail.isEmpty() || password.isEmpty()) {
            showErrorMessage("Vui lòng điền đầy đủ thông tin đăng nhập!");
            return;
        }

        cmdLogin.setText("Đang đăng nhập...");
        cmdLogin.setEnabled(false);

        SwingUtilities.invokeLater(() -> {
            try {
                User user = userService.authenticate(usernameOrEmail, password);
                if (user != null) {
                    showSuccessMessage("Đăng nhập thành công! Chào mừng " + user.getFullName());
                    Application.setCurrentUser(user);
                    Application.login();
                } else {
                    showErrorMessage("Tên đăng nhập/email hoặc mật khẩu không chính xác!");
                }
            } catch (SQLException ex) {
                showErrorMessage("Lỗi kết nối cơ sở dữ liệu: " + ex.getMessage());
            } finally {
                cmdLogin.setText("ĐĂNG NHẬP");
                cmdLogin.setEnabled(true);
            }
        });
    }

    private void handleRegister() {
        String fullName = txtRegFullName.getText().trim();
        String username = txtRegUsername.getText().trim();
        String email = txtRegEmail.getText().trim();
        String phone = txtRegPhone.getText().trim();
        String password = new String(txtRegPassword.getPassword());
        String confirmPassword = new String(txtRegConfirmPassword.getPassword());

        if (fullName.isEmpty() || username.isEmpty() || email.isEmpty() ||
                phone.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            showErrorMessage("Vui lòng điền đầy đủ tất cả thông tin!");
            return;
        }

        if (fullName.length() < 2) {
            showErrorMessage("Họ tên phải có ít nhất 2 ký tự!");
            return;
        }

        if (username.length() < 3) {
            showErrorMessage("Tên đăng nhập phải có ít nhất 3 ký tự!");
            return;
        }

        if (!password.equals(confirmPassword)) {
            showErrorMessage("Mật khẩu xác nhận không khớp!");
            return;
        }

        if (password.length() < 6) {
            showErrorMessage("Mật khẩu phải có ít nhất 6 ký tự!");
            return;
        }

        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            showErrorMessage("Địa chỉ email không hợp lệ!");
            return;
        }

        if (!phone.matches("^[0-9]{10,11}$")) {
            showErrorMessage("Số điện thoại phải có 10-11 chữ số!");
            return;
        }

        cmdRegister.setText("Đang đăng ký...");
        cmdRegister.setEnabled(false);

        SwingUtilities.invokeLater(() -> {
            try {
                User user = userService.register(username, email, password, fullName);
                showSuccessMessage("Đăng ký thành công! Vui lòng đăng nhập để tiếp tục.");

                clearRegisterFields();
                cardLayout.show(mainPanel, "login");

            } catch (SQLException ex) {
                if (ex.getMessage().contains("already exists")) {
                    showErrorMessage("Tên đăng nhập hoặc email đã tồn tại!");
                } else {
                    showErrorMessage("Đăng ký thất bại: " + ex.getMessage());
                }
            } finally {
                cmdRegister.setText("ĐĂNG KÝ");
                cmdRegister.setEnabled(true);
            }
        });
    }

    private void showErrorMessage(String message) {
        JOptionPane.showMessageDialog(this, message, "Thông báo lỗi", JOptionPane.ERROR_MESSAGE);
    }

    private void showSuccessMessage(String message) {
        JOptionPane.showMessageDialog(this, message, "Thành công", JOptionPane.INFORMATION_MESSAGE);
    }

    private void clearRegisterFields() {
        txtRegFullName.setText("");
        txtRegUsername.setText("");
        txtRegEmail.setText("");
        txtRegPhone.setText("");
        txtRegPassword.setText("");
        txtRegConfirmPassword.setText("");
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Create gradient background
        GradientPaint gradient = new GradientPaint(
                0, 0, new Color(255, 255, 255, 240),
                0, getHeight(), new Color(245, 247, 250, 240)
        );

        int arc = UIScale.scale(25);
        g2.setPaint(gradient);
        g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), arc, arc));

        // Add subtle border
        g2.setColor(new Color(220, 220, 220, 100));
        g2.setStroke(new BasicStroke(1.5f));
        g2.draw(new RoundRectangle2D.Double(1, 1, getWidth()-2, getHeight()-2, arc-1, arc-1));

        g2.dispose();
        super.paintComponent(g);
    }
}