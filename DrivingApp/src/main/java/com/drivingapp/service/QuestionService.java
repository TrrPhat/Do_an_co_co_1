package com.drivingapp.service;

import com.drivingapp.config.DatabaseConnection;
import com.drivingapp.model.Question;
import com.drivingapp.model.Category;
import com.drivingapp.model.LicenseType;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class QuestionService {
    private final Connection conn;

    public QuestionService() throws SQLException {
        this.conn = DatabaseConnection.getDataSource().getConnection();
    }

    public List<Question> getAllQuestions(String licenseType, String searchText) throws SQLException {
        List<Question> questions = new ArrayList<>();
        
        StringBuilder queryBuilder = new StringBuilder(
            "SELECT q.*, c.name as category_name, lt.code as license_code " +
            "FROM questions q " +
            "JOIN categories c ON q.category_id = c.id " +
            "JOIN license_questions lq ON q.id = lq.question_id " +
            "JOIN license_types lt ON lq.license_type_id = lt.id "
        );

        boolean hasConditions = false;
        
        if (!"Tất cả".equals(licenseType)) {
            queryBuilder.append("WHERE lt.code = ? ");
            hasConditions = true;
        }
        
        if (searchText != null && !searchText.isEmpty()) {
            queryBuilder.append(hasConditions ? "AND " : "WHERE ");
            queryBuilder.append("(q.content LIKE ? OR q.explanation LIKE ? OR c.name LIKE ?) ");
        }
        
        queryBuilder.append("ORDER BY q.id");
        
        try (PreparedStatement stmt = conn.prepareStatement(queryBuilder.toString())) {
            int paramIndex = 1;
            if (!"Tất cả".equals(licenseType)) {
                stmt.setString(paramIndex++, licenseType);
            }
            if (searchText != null && !searchText.isEmpty()) {
                String searchPattern = "%" + searchText + "%";
                stmt.setString(paramIndex++, searchPattern);
                stmt.setString(paramIndex++, searchPattern);
                stmt.setString(paramIndex, searchPattern);
            }
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Question question = new Question();
                    question.setId(rs.getInt("id"));
                    question.setContent(rs.getString("content"));
                    question.setCategoryId(rs.getInt("category_id"));
                    question.setCategoryName(rs.getString("category_name"));
                    question.setLicenseCode(rs.getString("license_code"));
                    question.setCritical(rs.getBoolean("is_critical"));
                    question.setExplanation(rs.getString("explanation"));
                    questions.add(question);
                }
            }
        }
        
        return questions;
    }

    public List<Question> getQuestionsByCategory(int categoryId, int licenseTypeId) throws SQLException {
        List<Question> questions = new ArrayList<>();
        String query = """
            SELECT q.id, q.content, q.is_critical, q.explanation, lt.code as license_code
            FROM questions q
            JOIN license_questions lq ON q.id = lq.question_id
            JOIN license_types lt ON lq.license_type_id = lt.id
            WHERE q.category_id = ? AND lt.id = ?
            ORDER BY q.id
            """;
            
        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, categoryId);
            stmt.setInt(2, licenseTypeId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Question question = new Question();
                    question.setId(rs.getInt("id"));
                    question.setContent(rs.getString("content"));
                    question.setCritical(rs.getBoolean("is_critical"));
                    question.setExplanation(rs.getString("explanation"));
                    question.setLicenseCode(rs.getString("license_code"));
                    questions.add(question);
                }
            }
        }
        
        return questions;
    }

    public List<Category> getAllCategories() throws SQLException {
        List<Category> categories = new ArrayList<>();
        String query = "SELECT id, name, description FROM categories ORDER BY id";
        
        try (PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                Category category = new Category();
                category.setId(rs.getInt("id"));
                category.setName(rs.getString("name"));
                category.setDescription(rs.getString("description"));
                categories.add(category);
            }
        }
        
        return categories;
    }

    public List<LicenseType> getAllLicenseTypes() throws SQLException {
        List<LicenseType> licenseTypes = new ArrayList<>();
        String query = "SELECT id, code, name FROM license_types ORDER BY code";
        
        try (PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                LicenseType type = new LicenseType();
                type.setId(rs.getInt("id"));
                type.setCode(rs.getString("code"));
                type.setName(rs.getString("name"));
                licenseTypes.add(type);
            }
        }
        
        return licenseTypes;
    }
} 