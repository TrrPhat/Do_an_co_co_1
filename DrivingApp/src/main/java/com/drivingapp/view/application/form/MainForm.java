package com.drivingapp.view.application.form;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.extras.FlatSVGIcon;
import com.formdev.flatlaf.util.UIScale;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.ComponentOrientation;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Insets;
import java.awt.LayoutManager;
import java.awt.event.ActionEvent;
import javax.swing.JButton;
import javax.swing.JLayeredPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.border.EmptyBorder;
import com.drivingapp.view.application.Application;
import com.drivingapp.view.menu.Menu;
import com.drivingapp.view.menu.MenuAction;
import com.drivingapp.model.User;
import javax.swing.JOptionPane;

/**
 *
 * @author Raven
 */
public class MainForm extends JLayeredPane {

    public MainForm() {
        init();
    }

    private void init() {
        setBorder(new EmptyBorder(5, 5, 5, 5));
        setLayout(new MainFormLayout());
        
        // Initialize menu
        menu = new Menu();
        
        // Initialize main content panel with scroll support
        panelBody = new JPanel(new BorderLayout());
        panelBody.setMinimumSize(new Dimension(800, 600));
        panelBody.setPreferredSize(new Dimension(1024, 768));
        
        // Create scroll pane for content
        scrollPane = new JScrollPane(panelBody);
        scrollPane.setBorder(null);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        
        initMenuArrowIcon();
        menuButton.putClientProperty(FlatClientProperties.STYLE, ""
                + "background:$Menu.button.background;"
                + "arc:999;"
                + "focusWidth:0;"
                + "borderWidth:0");
        menuButton.addActionListener((ActionEvent e) -> {
            setMenuFull(!menu.isMenuFull());
        });
        
        initMenuEvent();
        setLayer(menuButton, JLayeredPane.POPUP_LAYER);
        add(menuButton);
        add(menu);
        add(scrollPane);
    }

    @Override
    public void applyComponentOrientation(ComponentOrientation o) {
        super.applyComponentOrientation(o);
        initMenuArrowIcon();
    }

    private void initMenuArrowIcon() {
        if (menuButton == null) {
            menuButton = new JButton();
        }
        String icon = (getComponentOrientation().isLeftToRight()) ? "menu_left.svg" : "menu_right.svg";
        menuButton.setIcon(new FlatSVGIcon("icon/" + icon));
    }

    private void initMenuEvent() {
        menu.addMenuEvent((int index, int subIndex, MenuAction action) -> {
            try {
                if (index == 0) {
                    User currentUser = Application.getCurrentUser();
                    if (currentUser != null) {
                        Application.showForm(new FormDashboard(currentUser.getId()));
                    } else {
                        JOptionPane.showMessageDialog(null,
                            "Vui lòng đăng nhập để xem thống kê",
                            "Lỗi",
                            JOptionPane.ERROR_MESSAGE);
                        action.cancel();
                    }
                } else if (index == 1) {
                    switch (subIndex) {
                        case 1:
                            Application.showForm(new FormAllQuestions());
                            break;
                        case 2:
                            Application.showForm(new FormCategoryQuestions());
                            break;
                        case 3:
                            Application.showForm(new FormMockTest());
                            break;
                        default:
                            action.cancel();
                    }
                } else if (index == 2) {
                    Application.showForm(new FormTestHistory());
                } else if (index == 3) {
                    Application.showForm(new FormProfile());
                } else if (index == 4) {
                    Application.showForm(new FormSettings());
                } else if (index == 5) {
                    Application.logout();
                } else {
                    action.cancel();
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null,
                    "Lỗi khi mở form: " + e.getMessage(),
                    "Lỗi Menu",
                    JOptionPane.ERROR_MESSAGE);
                action.cancel();
            }
        });
    }

    private void setMenuFull(boolean full) {
        String icon;
        if (getComponentOrientation().isLeftToRight()) {
            icon = (full) ? "menu_left.svg" : "menu_right.svg";
        } else {
            icon = (full) ? "menu_right.svg" : "menu_left.svg";
        }
        menuButton.setIcon(new FlatSVGIcon("icon/" + icon, 0.8f));
        menu.setMenuFull(full);
        revalidate();
    }

    public void hideMenu() {
        menu.hideMenuItem();
    }

    public void showForm(Component component) {
        panelBody.removeAll();
        panelBody.add(component);
        
        if (component.getPreferredSize().width == 0 || component.getPreferredSize().height == 0) {
            component.setPreferredSize(new Dimension(800, 600));
        }
        
        panelBody.revalidate();
        panelBody.repaint();
        scrollPane.revalidate();
        scrollPane.repaint();
    }

    public void setSelectedMenu(int index, int subIndex) {
        menu.setSelectedMenu(index, subIndex);
    }

    private Menu menu;
    private JPanel panelBody;
    private JButton menuButton;
    private JScrollPane scrollPane;

    private class MainFormLayout implements LayoutManager {

        @Override
        public void addLayoutComponent(String name, Component comp) {
        }

        @Override
        public void removeLayoutComponent(Component comp) {
        }

        @Override
        public Dimension preferredLayoutSize(Container parent) {
            synchronized (parent.getTreeLock()) {
                return new Dimension(1024, 768);
            }
        }

        @Override
        public Dimension minimumLayoutSize(Container parent) {
            synchronized (parent.getTreeLock()) {
                return new Dimension(800, 600);
            }
        }

        @Override
        public void layoutContainer(Container parent) {
            synchronized (parent.getTreeLock()) {
                boolean ltr = parent.getComponentOrientation().isLeftToRight();
                Insets insets = UIScale.scale(parent.getInsets());
                int x = insets.left;
                int y = insets.top;
                int width = parent.getWidth() - (insets.left + insets.right);
                int height = parent.getHeight() - (insets.top + insets.bottom);
                
                width = Math.max(width, 800);
                height = Math.max(height, 600);
                
                int menuWidth = UIScale.scale(menu.isMenuFull() ? menu.getMenuMaxWidth() : menu.getMenuMinWidth());
                int menuX = ltr ? x : x + width - menuWidth;
                menu.setBounds(menuX, y, menuWidth, height);
                
                int menuButtonWidth = menuButton.getPreferredSize().width;
                int menuButtonHeight = menuButton.getPreferredSize().height;
                int menubX;
                if (ltr) {
                    menubX = (int) (x + menuWidth - (menuButtonWidth * (menu.isMenuFull() ? 0.5f : 0.3f)));
                } else {
                    menubX = (int) (menuX - (menuButtonWidth * (menu.isMenuFull() ? 0.5f : 0.7f)));
                }
                menuButton.setBounds(menubX, UIScale.scale(30), menuButtonWidth, menuButtonHeight);
                
                int gap = UIScale.scale(5);
                int bodyWidth = width - menuWidth - gap;
                int bodyHeight = height;
                int bodyx = ltr ? (x + menuWidth + gap) : x;
                int bodyy = y;
                
                scrollPane.setBounds(bodyx, bodyy, bodyWidth, bodyHeight);
            }
        }
    }
}
