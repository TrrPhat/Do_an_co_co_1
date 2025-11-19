package com.drivingapp.utils;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

public class UIUtils {

    private static final java.time.format.DateTimeFormatter TIME_FORMATTER = java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss dd/MM/yyyy");

    public static String getCurrentTimeString() {
        return LocalDateTime.now().format(TIME_FORMATTER);
    }
    
    public static String getTimeAgo(LocalDateTime timestamp) {
        LocalDateTime now = LocalDateTime.now();
        long minutes = ChronoUnit.MINUTES.between(timestamp, now);
        long hours = ChronoUnit.HOURS.between(timestamp, now);
        long days = ChronoUnit.DAYS.between(timestamp, now);
        
        if (minutes < 60) {
            return minutes <= 1 ? "1 phút trước" : minutes + " phút trước";
        } else if (hours < 24) {
            return hours == 1 ? "1 giờ trước" : hours + " giờ trước";
        } else {
            return days == 1 ? "1 ngày trước" : days + " ngày trước";
        }
    }
} 