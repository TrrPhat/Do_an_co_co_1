package com.drivingapp.model;

import java.util.Objects;

/**
 * Entity class representing an answer to a question
 */
public class Answer {
    private int id;
    private int questionId;
    private String content;
    private boolean isCorrect;
    private int orderNum;

    /**
     * Default constructor
     */
    public Answer() {
    }

    /**
     * Constructor with essential fields
     *
     * @param content   Answer content text
     * @param isCorrect Whether this is the correct answer
     */
    public Answer(String content, boolean isCorrect) {
        this.content = content;
        this.isCorrect = isCorrect;
        this.orderNum = 0;
    }

    /**
     * Full constructor
     *
     * @param id         Answer ID
     * @param questionId Question ID this answer belongs to
     * @param content    Answer content text
     * @param isCorrect  Whether this is the correct answer
     * @param orderNum   Display order number
     */
    public Answer(int id, int questionId, String content, boolean isCorrect, int orderNum) {
        this.id = id;
        this.questionId = questionId;
        this.content = content;
        this.isCorrect = isCorrect;
        this.orderNum = orderNum;
    }

    // Getters and Setters

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getQuestionId() {
        return questionId;
    }

    public void setQuestionId(int questionId) {
        this.questionId = questionId;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public boolean isCorrect() {
        return isCorrect;
    }

    public void setCorrect(boolean correct) {
        isCorrect = correct;
    }

    public int getOrderNum() {
        return orderNum;
    }

    public void setOrderNum(int orderNum) {
        this.orderNum = orderNum;
    }

    /**
     * Validate that the answer has valid content
     *
     * @return true if valid, false otherwise
     */
    public boolean isValid() {
        return content != null && !content.trim().isEmpty();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Answer answer = (Answer) o;
        return id == answer.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Answer{" +
                "id=" + id +
                ", content='" + content + '\'' +
                ", isCorrect=" + isCorrect +
                ", orderNum=" + orderNum +
                '}';
    }
} 