package com.drivingapp.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Entity class representing user statistics
 */
public class UserStats {
    private int userId;
    private int totalTests;
    private int passedTests;
    private int failedTests;
    private double averageScore;
    private int totalPracticeTime;
    private int totalCorrect;
    private int totalQuestions;
    private int studyTimeMinutes;
    private int currentStreak;
    private int bestStreak;
    private LocalDate lastStudyDate;
    private LocalDateTime updatedAt;
    private String licenseType;
    
    /**
     * Default constructor
     */
    public UserStats() {
        this.totalTests = 0;
        this.passedTests = 0;
        this.failedTests = 0;
        this.averageScore = 0.0;
        this.totalPracticeTime = 0;
        this.totalCorrect = 0;
        this.totalQuestions = 0;
        this.studyTimeMinutes = 0;
        this.currentStreak = 0;
        this.bestStreak = 0;
        this.updatedAt = LocalDateTime.now();
    }
    
    /**
     * Constructor with user ID
     * @param userId User ID
     */
    public UserStats(int userId) {
        this();
        this.userId = userId;
    }
    
    /**
     * Add test result to statistics
     * @param questionsCount Number of questions in test
     * @param correctAnswers Number of correct answers
     * @param durationInMinutes Test duration in minutes
     */
    public void addTestResult(int questionsCount, int correctAnswers, int durationInMinutes) {
        this.totalTests++;
        this.totalQuestions += questionsCount;
        this.totalCorrect += correctAnswers;
        this.studyTimeMinutes += durationInMinutes;
        this.lastStudyDate = LocalDate.now();
        this.updatedAt = LocalDateTime.now();
        updateStreak();
    }
    
    /**
     * Add practice session to statistics
     * @param questionsAnswered Number of questions answered
     * @param correctAnswers Number of correct answers
     * @param durationInMinutes Practice duration in minutes
     */
    public void addPracticeSession(int questionsAnswered, int correctAnswers, int durationInMinutes) {
        this.totalQuestions += questionsAnswered;
        this.totalCorrect += correctAnswers;
        this.studyTimeMinutes += durationInMinutes;
        this.lastStudyDate = LocalDate.now();
        this.updatedAt = LocalDateTime.now();
        updateStreak();
    }
    
    /**
     * Update study streak
     */
    private void updateStreak() {
        LocalDate today = LocalDate.now();
        
        if (lastStudyDate != null) {
            if (lastStudyDate.equals(today)) {
                // Already updated today
                return;
            } else if (lastStudyDate.equals(today.minusDays(1))) {
                // Consecutive day
                currentStreak++;
                if (currentStreak > bestStreak) {
                    bestStreak = currentStreak;
                }
            } else {
                // Streak broken
                currentStreak = 1;
            }
        } else {
            // First study day
            currentStreak = 1;
            bestStreak = 1;
        }
    }
    
    /**
     * Get percentage of correct answers
     * @return Percentage of correct answers
     */
    public double getCorrectPercentage() {
        if (totalQuestions == 0) {
            return 0.0;
        }
        return (double) totalCorrect / totalQuestions * 100;
    }
    
    // Getters and Setters
    
    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public int getTotalTests() {
        return totalTests;
    }

    public void setTotalTests(int totalTests) {
        this.totalTests = totalTests;
    }

    public int getPassedTests() {
        return passedTests;
    }

    public void setPassedTests(int passedTests) {
        this.passedTests = passedTests;
    }

    public int getFailedTests() {
        return failedTests;
    }

    public void setFailedTests(int failedTests) {
        this.failedTests = failedTests;
    }

    public double getAverageScore() {
        return averageScore;
    }

    public void setAverageScore(double averageScore) {
        this.averageScore = averageScore;
    }

    public int getTotalPracticeTime() {
        return totalPracticeTime;
    }

    public void setTotalPracticeTime(int totalPracticeTime) {
        this.totalPracticeTime = totalPracticeTime;
    }

    public int getTotalCorrect() {
        return totalCorrect;
    }

    public void setTotalCorrect(int totalCorrect) {
        this.totalCorrect = totalCorrect;
    }

    public int getTotalQuestions() {
        return totalQuestions;
    }

    public void setTotalQuestions(int totalQuestions) {
        this.totalQuestions = totalQuestions;
    }

    public int getStudyTimeMinutes() {
        return studyTimeMinutes;
    }

    public void setStudyTimeMinutes(int studyTimeMinutes) {
        this.studyTimeMinutes = studyTimeMinutes;
    }

    public int getCurrentStreak() {
        return currentStreak;
    }

    public void setCurrentStreak(int currentStreak) {
        this.currentStreak = currentStreak;
    }

    public int getBestStreak() {
        return bestStreak;
    }

    public void setBestStreak(int bestStreak) {
        this.bestStreak = bestStreak;
    }

    public LocalDate getLastStudyDate() {
        return lastStudyDate;
    }

    public void setLastStudyDate(LocalDate lastStudyDate) {
        this.lastStudyDate = lastStudyDate;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public String getLicenseType() {
        return licenseType;
    }

    public void setLicenseType(String licenseType) {
        this.licenseType = licenseType;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        UserStats userStats = (UserStats) o;
        return userId == userStats.userId;
    }

    @Override
    public int hashCode() {
        return Objects.hash(userId);
    }

    @Override
    public String toString() {
        return "UserStats{" +
                "userId=" + userId +
                ", totalTests=" + totalTests +
                ", passedTests=" + passedTests +
                ", failedTests=" + failedTests +
                ", averageScore=" + averageScore +
                ", totalPracticeTime=" + totalPracticeTime +
                ", totalCorrect=" + totalCorrect +
                ", totalQuestions=" + totalQuestions +
                ", studyTimeMinutes=" + studyTimeMinutes +
                ", currentStreak=" + currentStreak +
                ", bestStreak=" + bestStreak +
                ", lastStudyDate=" + lastStudyDate +
                ", updatedAt=" + updatedAt +
                ", licenseType=" + licenseType +
                '}';
    }

    public void updateStats(boolean passed, double score, int practiceTime) {
        totalTests++;
        if (passed) {
            passedTests++;
        } else {
            failedTests++;
        }
        
        // Update average score
        averageScore = ((averageScore * (totalTests - 1)) + score) / totalTests;
        
        // Add practice time
        totalPracticeTime += practiceTime;
    }
} 