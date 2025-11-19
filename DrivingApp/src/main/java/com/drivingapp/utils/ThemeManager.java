package com.drivingapp.utils;

import com.formdev.flatlaf.*;
import javax.swing.*;
import java.awt.Window;
import java.util.*;
import com.formdev.flatlaf.themes.FlatMacLightLaf;
import com.formdev.flatlaf.themes.FlatMacDarkLaf;

public class ThemeManager {
    private static final Map<String, String> themeMap = new LinkedHashMap<>();
    
    static {
        // Core Themes - These are guaranteed to exist
        themeMap.put("FlatLaf Light", FlatLightLaf.class.getName());
        themeMap.put("FlatLaf Dark", FlatDarkLaf.class.getName());
        themeMap.put("FlatLaf IntelliJ", FlatIntelliJLaf.class.getName());
        themeMap.put("FlatLaf Darcula", FlatDarculaLaf.class.getName());
        
        // macOS themes (if available)
        try {
            themeMap.put("FlatLaf macOS Light", FlatMacLightLaf.class.getName());
            themeMap.put("FlatLaf macOS Dark", FlatMacDarkLaf.class.getName());
        } catch (NoClassDefFoundError e) {
            // macOS themes not available on this platform
        }
        
        // IntelliJ Themes - Add only if classes exist
        addThemeIfExists("Arc", "com.formdev.flatlaf.intellijthemes.FlatArcIJTheme");
        addThemeIfExists("Arc - Orange", "com.formdev.flatlaf.intellijthemes.FlatArcOrangeIJTheme");
        addThemeIfExists("Arc Dark", "com.formdev.flatlaf.intellijthemes.FlatArcDarkIJTheme");
        addThemeIfExists("Arc Dark - Orange", "com.formdev.flatlaf.intellijthemes.FlatArcDarkOrangeIJTheme");
        addThemeIfExists("Carbon", "com.formdev.flatlaf.intellijthemes.FlatCarbonIJTheme");
        addThemeIfExists("Cobalt 2", "com.formdev.flatlaf.intellijthemes.FlatCobalt2IJTheme");
        addThemeIfExists("Cyan light", "com.formdev.flatlaf.intellijthemes.FlatCyanLightIJTheme");
        addThemeIfExists("Dark Flat", "com.formdev.flatlaf.intellijthemes.FlatDarkFlatIJTheme");
        addThemeIfExists("Dark purple", "com.formdev.flatlaf.intellijthemes.FlatDarkPurpleIJTheme");
        addThemeIfExists("Dracula", "com.formdev.flatlaf.intellijthemes.FlatDraculaIJTheme");
        addThemeIfExists("Gradianto Dark Fuchsia", "com.formdev.flatlaf.intellijthemes.FlatGradiantoDarkFuchsiaIJTheme");
        addThemeIfExists("Gradianto Deep Ocean", "com.formdev.flatlaf.intellijthemes.FlatGradiantoDeepOceanIJTheme");
        addThemeIfExists("Gradianto Midnight Blue", "com.formdev.flatlaf.intellijthemes.FlatGradiantoMidnightBlueIJTheme");
        addThemeIfExists("Gradianto Nature Green", "com.formdev.flatlaf.intellijthemes.FlatGradiantoNatureGreenIJTheme");
        addThemeIfExists("Gray", "com.formdev.flatlaf.intellijthemes.FlatGrayIJTheme");
        addThemeIfExists("Gruvbox Dark Hard", "com.formdev.flatlaf.intellijthemes.FlatGruvboxDarkHardIJTheme");
        addThemeIfExists("Hiberbee Dark", "com.formdev.flatlaf.intellijthemes.FlatHiberbeeDarkIJTheme");
        addThemeIfExists("High contrast", "com.formdev.flatlaf.intellijthemes.FlatHighContrastIJTheme");
        addThemeIfExists("Light Flat", "com.formdev.flatlaf.intellijthemes.FlatLightFlatIJTheme");
        addThemeIfExists("Material Design Dark", "com.formdev.flatlaf.intellijthemes.FlatMaterialDesignDarkIJTheme");
        addThemeIfExists("Monocai", "com.formdev.flatlaf.intellijthemes.FlatMonocaiIJTheme");
        addThemeIfExists("Monokai Pro", "com.formdev.flatlaf.intellijthemes.FlatMonokaiProIJTheme");
        addThemeIfExists("Nord", "com.formdev.flatlaf.intellijthemes.FlatNordIJTheme");
        addThemeIfExists("One Dark", "com.formdev.flatlaf.intellijthemes.FlatOneDarkIJTheme");
        addThemeIfExists("Solarized Dark", "com.formdev.flatlaf.intellijthemes.FlatSolarizedDarkIJTheme");
        addThemeIfExists("Solarized Light", "com.formdev.flatlaf.intellijthemes.FlatSolarizedLightIJTheme");
        addThemeIfExists("Spacegray", "com.formdev.flatlaf.intellijthemes.FlatSpacegrayIJTheme");
        addThemeIfExists("Vuesion", "com.formdev.flatlaf.intellijthemes.FlatVuesionIJTheme");
    }
    
    private static void addThemeIfExists(String displayName, String className) {
        try {
            Class.forName(className);
            themeMap.put(displayName, className);
        } catch (ClassNotFoundException e) {
            // Theme class not found, skip it
            System.out.println("Theme not available: " + displayName);
        }
    }
    
    public static List<String> getAvailableThemes() {
        return new ArrayList<>(themeMap.keySet());
    }
    
    public static boolean setTheme(String themeClassName) {
        try {
            // Load and set the theme class
            Class<?> themeClass = Class.forName(themeClassName);
            LookAndFeel lookAndFeel = (LookAndFeel) themeClass.getDeclaredConstructor().newInstance();
            UIManager.setLookAndFeel(lookAndFeel);
            
            // Update all open windows
            for (Window window : Window.getWindows()) {
                SwingUtilities.updateComponentTreeUI(window);
                window.repaint();
            }
            return true;
        } catch (Exception e) {
            System.err.println("Failed to set theme: " + themeClassName);
            e.printStackTrace();
            return false;
        }
    }
    
    public static String getCurrentTheme() {
        LookAndFeel current = UIManager.getLookAndFeel();
        if (current == null) {
            return "Unknown";
        }
        
        for (Map.Entry<String, String> entry : themeMap.entrySet()) {
            if (entry.getValue().equals(current.getClass().getName())) {
                return entry.getKey();
            }
        }
        return "Unknown";
    }
    
    public static void initializeDefaultTheme() {
        try {
            UIManager.setLookAndFeel(new FlatLightLaf());
        } catch (Exception e) {
            System.err.println("Failed to initialize default theme");
            e.printStackTrace();
        }
    }
}