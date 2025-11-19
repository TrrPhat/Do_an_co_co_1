package com.drivingapp.model;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * Entity class representing a user test attempt
 */
public class Test {
    private int id;
    private int userId;
    private int licenseTypeId;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private double score;
    private int totalQuestions;
    private int correctAnswers;
    private boolean isCompleted;
    private List<TestAnswer> testAnswers;
    private Date testDate;
    private int duration;
    private String licenseCode;
    private String licenseName;
    private int criticalQuestions;
    private int criticalWrong;
    private TestStatus status;
    
    /**
     * Default constructor
     */
    public Test() {
        this.startTime = LocalDateTime.now();
        this.isCompleted = false;
        this.score = 0.0;
        this.totalQuestions = 0;
        this.correctAnswers = 0;
        this.criticalQuestions = 0;
        this.criticalWrong = 0;
        this.testAnswers = new ArrayList<>();
    }
    
    /**
     * Constructor for new test
     * @param userId User ID
     * @param licenseTypeId License type ID
     * @param totalQuestions Number of questions in test
     */
    public Test(int userId, int licenseTypeId, int totalQuestions) {
        this();
        this.userId = userId;
        this.licenseTypeId = licenseTypeId;
        this.totalQuestions = totalQuestions;
    }
    
    /**
     * Full constructor
     * @param id Test ID
     * @param userId User ID
     * @param licenseTypeId License type ID
     * @param startTime Start time
     * @param endTime End time
     * @param score Score
     * @param totalQuestions Total questions
     * @param correctAnswers Correct answers
     * @param completed Completion status
     */
    public Test(int id, int userId, int licenseTypeId, LocalDateTime startTime, LocalDateTime endTime,
                double score, int totalQuestions, int correctAnswers, boolean completed) {
        this.id = id;
        this.userId = userId;
        this.licenseTypeId = licenseTypeId;
        this.startTime = startTime;
        this.endTime = endTime;
        this.score = score;
        this.totalQuestions = totalQuestions;
        this.correctAnswers = correctAnswers;
        this.isCompleted = completed;
        this.testAnswers = new ArrayList<>();
    }
    
    // Getters and Setters
    
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public int getUserId() {
        return userId;
    }
    
    public void setUserId(int userId) {
        this.userId = userId;
    }
    
    public int getLicenseTypeId() {
        return licenseTypeId;
    }
    
    public void setLicenseTypeId(int licenseTypeId) {
        this.licenseTypeId = licenseTypeId;
    }
    
    public LocalDateTime getStartTime() {
        return startTime;
    }
    
    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }
    
    public LocalDateTime getEndTime() {
        return endTime;
    }
    
    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }
    
    public double getScore() {
        return score;
    }
    
    public void setScore(double score) {
        this.score = score;
    }
    
    public int getTotalQuestions() {
        return totalQuestions;
    }
    
    public void setTotalQuestions(int totalQuestions) {
        this.totalQuestions = totalQuestions;
    }
    
    public int getCorrectAnswers() {
        return correctAnswers;
    }
    
    public void setCorrectAnswers(int correctAnswers) {
        this.correctAnswers = correctAnswers;
    }
    
    public boolean isCompleted() {
        return isCompleted;
    }
    
    public void setCompleted(boolean completed) {
        this.isCompleted = completed;
    }
    
    public List<TestAnswer> getTestAnswers() {
        return testAnswers;
    }
    
    public void setTestAnswers(List<TestAnswer> testAnswers) {
        this.testAnswers = testAnswers != null ? testAnswers : new ArrayList<>();
    }
    
    /**
     * Add an answer to the test
     * @param testAnswer The test answer
     */
    public void addTestAnswer(TestAnswer testAnswer) {
        if (testAnswer != null) {
            if (testAnswers == null) {
                testAnswers = new ArrayList<>();
            }
            testAnswers.add(testAnswer);
        }
    }
    
    /**
     * Calculate score based on correct answers
     * @return The calculated score as a percentage
     */
    public double calculateScore() {
        if (totalQuestions == 0) {
            return 0.0;
        }
        
        // Calculate based on correct answers
        double calculatedScore = (double) correctAnswers / totalQuestions * 100;
        this.score = Math.round(calculatedScore * 10) / 10.0; // Round to 1 decimal place
        return this.score;
    }
    
    /**
     * Get the duration of the test in minutes
     * @return Duration in minutes
     */
    public int getDuration() {
        if (startTime == null || endTime == null) {
            return duration;
        }
        Duration testDuration = Duration.between(startTime, endTime);
        return (int) testDuration.toMinutes();
    }
    
    public void setDuration(int duration) {
        this.duration = duration;
    }
    
    /**
     * Check if the test is passed
     * @param passingPercentage The passing percentage
     * @return True if passed, false otherwise
     */
    public boolean isPassed(double passingPercentage) {
        return isCompleted && score >= passingPercentage;
    }
    
    /**
     * Get the completion progress as a percentage
     * @return The progress percentage (0.0 - 1.0)
     */
    public double getProgress() {
        if (totalQuestions == 0) {
            return 0.0;
        }
        
        int answeredCount = testAnswers != null ? testAnswers.size() : 0;
        return (double) answeredCount / totalQuestions;
    }
    
    /**
     * Complete the test and calculate final score
     */
    public void complete() {
        this.endTime = LocalDateTime.now();
        this.isCompleted = true;
        calculateScore();
    }
    
    public Date getTestDate() {
        return testDate;
    }
    
    public void setTestDate(Date testDate) {
        this.testDate = testDate;
    }
    
    public String getLicenseType() {
        switch (licenseTypeId) {
            case 1: return "A1";
            case 2: return "A2";
            case 3: return "B1";
            case 4: return "B2";
            case 5: return "C";
            case 6: return "D";
            default: return "Unknown";
        }
    }
    
    public boolean isPassed() {
        return score >= 80.0; // 80% is passing score
    }
    
    public void setPassed(boolean passed) {
        this.isCompleted = passed;
    }
    
    public String getLicenseCode() {
        return licenseCode;
    }
    
    public void setLicenseCode(String licenseCode) {
        this.licenseCode = licenseCode;
    }
    
    public String getLicenseName() {
        return licenseName;
    }
    
    public void setLicenseName(String licenseName) {
        this.licenseName = licenseName;
    }
    
    public int getCriticalQuestions() {
        return criticalQuestions;
    }
    
    public void setCriticalQuestions(int criticalQuestions) {
        this.criticalQuestions = criticalQuestions;
    }
    
    public int getCriticalWrong() {
        return criticalWrong;
    }
    
    public void setCriticalWrong(int criticalWrong) {
        this.criticalWrong = criticalWrong;
    }
    
    public TestStatus getStatus() {
        return status;
    }
    
    public void setStatus(TestStatus status) {
        this.status = status;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Test test = (Test) o;
        return id == test.id;
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
    
    @Override
    public String toString() {
        return "Test{" +
                "id=" + id +
                ", userId=" + userId +
                ", licenseTypeId=" + licenseTypeId +
                ", completed=" + isCompleted +
                ", score=" + score +
                ", totalQuestions=" + totalQuestions +
                ", correctAnswers=" + correctAnswers +
                '}';
    }
} 