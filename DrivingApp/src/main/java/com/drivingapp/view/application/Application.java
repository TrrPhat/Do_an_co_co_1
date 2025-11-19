package com.drivingapp.view.application;

import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.extras.FlatAnimatedLafChange;
import com.formdev.flatlaf.fonts.roboto.FlatRobotoFont;
import com.formdev.flatlaf.themes.FlatMacDarkLaf;
import com.drivingapp.model.User;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.JOptionPane;

import com.drivingapp.view.application.form.MainForm;
import com.drivingapp.view.application.form.LoginForm;
import com.formdev.flatlaf.themes.FlatMacLightLaf;

public class Application extends javax.swing.JFrame {

    private static Application app;
    private final MainForm mainForm;
    private final LoginForm loginForm;
    private static User currentUser;

    public Application() {
        initComponents();
        setSize(new Dimension(1366, 768));
        setMinimumSize(new Dimension(1024, 768));
        setLocationRelativeTo(null);
        mainForm = new MainForm();
        loginForm = new LoginForm();
        setContentPane(loginForm);
        app = this;
    }

    public static void initializeApplication() {
        if (app == null) {
            try {
                FlatRobotoFont.install();
                FlatLaf.registerCustomDefaultsSource("raven.theme");
                UIManager.put("defaultFont", new Font(FlatRobotoFont.FAMILY, Font.PLAIN, 13));
                FlatMacLightLaf.setup();
                
                SwingUtilities.invokeLater(() -> {
                    app = new Application();
                    app.setVisible(true);
                });
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null, 
                    "Không thể khởi tạo ứng dụng. Vui lòng thử lại.\n\nLỗi: " + e.getMessage(),
                    "Lỗi Khởi Tạo",
                    JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            }
        }
    }

    public static void showForm(Component component) {
        try {
            if (app != null && app.mainForm != null) {
                app.mainForm.showForm(component);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null,
                "Lỗi khi hiển thị form: " + e.getMessage(),
                "Lỗi",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void setCurrentUser(User user) {
        currentUser = user;
    }

    public static User getCurrentUser() {
        return currentUser;
    }

    public static void login() {
        if (currentUser == null) {
            throw new IllegalStateException("No user is currently logged in");
        }
        if (app == null) {
            throw new IllegalStateException("Application not initialized");
        }
        
        SwingUtilities.invokeLater(() -> {
            try {
                FlatAnimatedLafChange.showSnapshot();
                app.setContentPane(app.mainForm);
                app.mainForm.applyComponentOrientation(app.getComponentOrientation());
                setSelectedMenu(0, 0);
                app.mainForm.hideMenu();
                SwingUtilities.updateComponentTreeUI(app.mainForm);
                FlatAnimatedLafChange.hideSnapshotWithAnimation();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null,
                    "Lỗi khi đăng nhập: " + e.getMessage(),
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    public static void logout() {
        currentUser = null;
        if (app != null) {
            SwingUtilities.invokeLater(() -> {
                try {
                    FlatAnimatedLafChange.showSnapshot();
                    app.setContentPane(app.loginForm);
                    app.loginForm.applyComponentOrientation(app.getComponentOrientation());
                    SwingUtilities.updateComponentTreeUI(app.loginForm);
                    FlatAnimatedLafChange.hideSnapshotWithAnimation();
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(null,
                        "Lỗi khi đăng xuất: " + e.getMessage(),
                        "Lỗi",
                        JOptionPane.ERROR_MESSAGE);
                }
            });
        }
    }

    public static void setSelectedMenu(int index, int subIndex) {
        if (app != null) {
            app.mainForm.setSelectedMenu(index, subIndex);
        }
    }

    @SuppressWarnings("unchecked")
    private void initComponents() {
        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Driving Test Application");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 1366, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 768, Short.MAX_VALUE)
        );

        pack();
    }

    public static void main(String args[]) {
        try {
            // Setup UI
            FlatRobotoFont.install();
            FlatLaf.registerCustomDefaultsSource("raven.theme");
            UIManager.put("defaultFont", new Font(FlatRobotoFont.FAMILY, Font.PLAIN, 13));
            FlatMacDarkLaf.setup();
            
            java.awt.EventQueue.invokeLater(() -> {
                try {
                    app = new Application();
                    app.setVisible(true);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            });
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, 
                "Không thể khởi tạo ứng dụng. Vui lòng thử lại.\n\nLỗi: " + e.getMessage(),
                "Lỗi Khởi Tạo",
                JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
    }

}
