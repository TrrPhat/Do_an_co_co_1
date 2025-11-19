package com.drivingapp.model;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Entity class representing a driving test question
 */
public class Question {
    private int id;
    private String content;
    private int categoryId;
    private String categoryName;
    private String licenseCode;
    private String explanation;
    private String imagePath;
    private boolean isCritical;
    private LocalDateTime createdAt;
    private List<Answer> answers;
    
    /**
     * Default constructor
     */
    public Question() {}
    
    /**
     * Constructor with essential fields
     * @param id Question ID
     * @param content Question text
     * @param categoryId Category ID
     * @param explanation Explanation for the question
     * @param imagePath Image path for the question
     * @param isCritical Whether the question is critical
     * @param createdAt Creation time for the question
     */
    public Question(int id, String content, int categoryId, String explanation, String imagePath, boolean isCritical, LocalDateTime createdAt) {
        this.id = id;
        this.content = content;
        this.categoryId = categoryId;
        this.explanation = explanation;
        this.imagePath = imagePath;
        this.isCritical = isCritical;
        this.createdAt = createdAt;
    }
    
    // Getters and setters
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public String getContent() {
        return content;
    }
    
    public void setContent(String content) {
        this.content = content;
    }
    
    public int getCategoryId() {
        return categoryId;
    }
    
    public void setCategoryId(int categoryId) {
        this.categoryId = categoryId;
    }
    
    public String getCategoryName() {
        return categoryName;
    }
    
    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }
    
    public String getLicenseCode() {
        return licenseCode;
    }
    
    public void setLicenseCode(String licenseCode) {
        this.licenseCode = licenseCode;
    }
    
    public String getExplanation() {
        return explanation;
    }
    
    public void setExplanation(String explanation) {
        this.explanation = explanation;
    }
    
    public String getImagePath() {
        return imagePath;
    }
    
    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }
    
    public boolean isCritical() {
        return isCritical;
    }
    
    public void setCritical(boolean critical) {
        isCritical = critical;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public List<Answer> getAnswers() {
        return answers;
    }
    
    public void setAnswers(List<Answer> answers) {
        this.answers = answers;
    }
} 