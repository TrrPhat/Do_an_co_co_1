package com.drivingapp.controller;

import com.drivingapp.model.Question;
import com.drivingapp.model.Category;
import com.drivingapp.model.LicenseType;
import com.drivingapp.service.QuestionService;

import java.sql.SQLException;
import java.util.List;

public class QuestionController {
    private final QuestionService questionService;

    public QuestionController() throws SQLException {
        this.questionService = new QuestionService();
    }

    public List<Question> getAllQuestions(String licenseType, String searchText) throws SQLException {
        return questionService.getAllQuestions(licenseType, searchText);
    }

    public List<Question> getQuestionsByCategory(int categoryId, int licenseTypeId) throws SQLException {
        return questionService.getQuestionsByCategory(categoryId, licenseTypeId);
    }

    public List<Category> getAllCategories() throws SQLException {
        return questionService.getAllCategories();
    }

    public List<LicenseType> getAllLicenseTypes() throws SQLException {
        return questionService.getAllLicenseTypes();
    }
} 