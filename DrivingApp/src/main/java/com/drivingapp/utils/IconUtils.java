package com.drivingapp.utils;

import com.formdev.flatlaf.extras.FlatSVGIcon;

import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Utility class for loading and managing SVG icons
 */
public class IconUtils {
    // Cache for loaded icons
    private static final Map<String, Icon> iconCache = new HashMap<>();
    
    // Base path for icons
    private static final String ICON_PATH = "icon/";
    
    /**
     * List of icon names for preloading
     */
    private static final String[] ICON_NAMES = {
        "practice.svg",
        "test.svg",
        "history.svg",
        "profile.svg",
        "settings.svg",
        "logout.svg",
        "light.svg",
        "dark.svg",
        "menu_left.svg",
        "menu_right.svg"
    };
    
    /**
     * Preload all icons
     */
    public static void preloadIcons() {
        for (String iconName : ICON_NAMES) {
            loadSVGIcon(iconName, 24);
        }
    }
    
    /**
     * Load an SVG icon
     * @param iconName Name of the icon file
     * @param size Size of the icon
     * @return The loaded icon, or null if loading fails
     */
    public static Icon loadSVGIcon(String iconName, int size) {
        String cacheKey = iconName + "-" + size;
        
        // Check if icon is already loaded
        if (iconCache.containsKey(cacheKey)) {
            return iconCache.get(cacheKey);
        }
        
        try {
            String resourcePath = ICON_PATH + iconName;

            
            // Create SVG icon with specific size and class loader
            FlatSVGIcon icon = new FlatSVGIcon(resourcePath, IconUtils.class.getClassLoader());
//            icon.setColorFilter(new FlatSVGIcon.ColorFilter(color -> new Color(103, 126, 234))); // Use primary color
            icon.derive(size, size);
            
            // Cache the icon
            iconCache.put(cacheKey, icon);
            
            return icon;
        } catch (Exception e) {
            System.err.println("Error loading icon: " + iconName);
            e.printStackTrace();
            return null;
        }
    }
    
    /**
     * Load an SVG icon with a custom color
     * @param iconName Name of the icon file
     * @param size Size of the icon
     * @param color Color to apply to the icon
     * @return The loaded icon, or null if loading fails
     */
    public static Icon loadSVGIcon(String iconName, int size, Color color) {
        String cacheKey = iconName + "-" + size + "-" + color.getRGB();
        
        // Check if icon is already loaded
        if (iconCache.containsKey(cacheKey)) {
            return iconCache.get(cacheKey);
        }
        
        try {
            // Create SVG icon with specific size and class loader
            FlatSVGIcon icon = new FlatSVGIcon(ICON_PATH + iconName, IconUtils.class.getClassLoader());
            icon.derive(size, size);
            
            // Apply color filter
            icon.setColorFilter(new FlatSVGIcon.ColorFilter(c -> color));
            
            // Cache the icon
            iconCache.put(cacheKey, icon);
            
            return icon;
        } catch (Exception e) {
            System.err.println("Error loading icon: " + e.getMessage());
            return null;
        }
    }
    
    /**
     * Get a scaled version of an icon
     * @param iconName Name of the icon file
     * @param width Width of the icon
     * @param height Height of the icon
     * @return The scaled icon, or null if loading fails
     */
    public static Icon getScaledIcon(String iconName, int width, int height) {
        String cacheKey = iconName + "-" + width + "-" + height;
        
        // Check if icon is already loaded
        if (iconCache.containsKey(cacheKey)) {
            return iconCache.get(cacheKey);
        }
        
        try {
            // Create SVG icon with specific size
            FlatSVGIcon icon = new FlatSVGIcon(ICON_PATH + iconName, width, height);
            
            // Cache the icon
            iconCache.put(cacheKey, icon);
            
            return icon;
        } catch (Exception e) {
            System.err.println("Error loading icon: " + e.getMessage());
            return null;
        }
    }
    
    /**
     * Create a button with an icon
     * @param iconName Name of the icon file
     * @param size Size of the icon
     * @param toolTip Tool tip text
     * @return The button with the icon
     */
    public static JButton createIconButton(String iconName, int size, String toolTip) {
        Icon icon = loadSVGIcon(iconName, size);
        JButton button = new JButton(icon);
        button.setToolTipText(toolTip);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }
    
    /**
     * Create a button with an icon and text
     * @param iconName Name of the icon file
     * @param size Size of the icon
     * @param text Text to display
     * @param toolTip Tool tip text
     * @return The button with the icon and text
     */
    public static JButton createIconTextButton(String iconName, int size, String text, String toolTip) {
        Icon icon = loadSVGIcon(iconName, size);
        JButton button = new JButton(text, icon);
        button.setToolTipText(toolTip);
        button.setIconTextGap(8);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        return button;
    }
    
    /**
     * Create a label with an icon
     * @param iconName Name of the icon file
     * @param size Size of the icon
     * @return The label with the icon
     */
    public static JLabel createIconLabel(String iconName, int size) {
        Icon icon = loadSVGIcon(iconName, size);
        return new JLabel(icon);
    }
} 