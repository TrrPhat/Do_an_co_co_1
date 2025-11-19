package com.drivingapp.model;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Entity class representing a test answer by a user
 */
public class TestAnswer {
    private int id;
    private int testId;
    private int questionId;
    private int answerId;
    private boolean isCorrect;
    private LocalDateTime answeredAt;
    private String questionContent;
    private String answerContent;
    
    /**
     * Default constructor
     */
    public TestAnswer() {
        this.answeredAt = LocalDateTime.now();
    }
    
    /**
     * Constructor with essential fields
     * @param testId Test ID
     * @param questionId Question ID
     * @param answerId Answer ID
     * @param correct Whether the answer is correct
     */
    public TestAnswer(int testId, int questionId, int answerId, boolean correct) {
        this();
        this.testId = testId;
        this.questionId = questionId;
        this.answerId = answerId;
        this.isCorrect = correct;
    }
    
    /**
     * Full constructor
     * @param id Test answer ID
     * @param testId Test ID
     * @param questionId Question ID
     * @param answerId Answer ID
     * @param correct Whether the answer is correct
     * @param answeredAt Answer timestamp
     */
    public TestAnswer(int id, int testId, int questionId, int answerId, boolean correct, LocalDateTime answeredAt) {
        this.id = id;
        this.testId = testId;
        this.questionId = questionId;
        this.answerId = answerId;
        this.isCorrect = correct;
        this.answeredAt = answeredAt != null ? answeredAt : LocalDateTime.now();
    }
    
    // Getters and Setters
    
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public int getTestId() {
        return testId;
    }
    
    public void setTestId(int testId) {
        this.testId = testId;
    }
    
    public int getQuestionId() {
        return questionId;
    }
    
    public void setQuestionId(int questionId) {
        this.questionId = questionId;
    }
    
    public int getAnswerId() {
        return answerId;
    }
    
    public void setAnswerId(int answerId) {
        this.answerId = answerId;
    }
    
    public boolean isCorrect() {
        return isCorrect;
    }
    
    public void setCorrect(boolean correct) {
        isCorrect = correct;
    }
    
    public LocalDateTime getAnsweredAt() {
        return answeredAt;
    }
    
    public void setAnsweredAt(LocalDateTime answeredAt) {
        this.answeredAt = answeredAt;
    }
    
    public String getQuestionContent() {
        return questionContent;
    }
    
    public void setQuestionContent(String questionContent) {
        this.questionContent = questionContent;
    }
    
    public String getAnswerContent() {
        return answerContent;
    }
    
    public void setAnswerContent(String answerContent) {
        this.answerContent = answerContent;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        TestAnswer that = (TestAnswer) o;
        return id == that.id;
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
    
    @Override
    public String toString() {
        return "TestAnswer{" +
                "id=" + id +
                ", testId=" + testId +
                ", questionId=" + questionId +
                ", answerId=" + answerId +
                ", correct=" + isCorrect +
                ", answeredAt=" + answeredAt +
                ", questionContent='" + questionContent + '\'' +
                ", answerContent='" + answerContent + '\'' +
                '}';
    }
} 