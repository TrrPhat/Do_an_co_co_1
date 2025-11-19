package com.drivingapp.model;

public class TestStats {
    private int totalQuestions;
    private int correctAnswers;
    private int criticalQuestions;
    private int criticalWrong;
    private double score;
    private TestStatus status;
    private long duration; // in minutes
    private int totalTests;
    private int passedTests;
    private double averageScore;
    private int highestScore;

    public TestStats() {}

    // Getters and Setters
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

    public double getScore() {
        return score;
    }

    public void setScore(double score) {
        this.score = score;
    }

    public TestStatus getStatus() {
        return status;
    }

    public void setStatus(TestStatus status) {
        this.status = status;
    }

    public long getDuration() {
        return duration;
    }

    public void setDuration(long duration) {
        this.duration = duration;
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

    public double getAverageScore() {
        return averageScore;
    }

    public void setAverageScore(double averageScore) {
        this.averageScore = averageScore;
    }

    public int getHighestScore() {
        return highestScore;
    }

    public void setHighestScore(int highestScore) {
        this.highestScore = highestScore;
    }
} 