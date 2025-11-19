package com.drivingapp.service;

import com.drivingapp.config.DatabaseConnection;
import com.drivingapp.model.Test;
import com.drivingapp.model.TestStats;
import com.drivingapp.model.Question;
import com.drivingapp.model.Answer;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.time.LocalDateTime;

public class TestService {
    private final Connection conn;

    public TestService() throws SQLException {
        this.conn = DatabaseConnection.getDataSource().getConnection();
    }

    public List<Test> getTestHistory(int userId, int licenseTypeId) throws SQLException {
        List<Test> tests = new ArrayList<>();
        String query = """
            SELECT t.*, lt.code as license_code
            FROM tests t
            JOIN license_types lt ON t.license_type_id = lt.id
            WHERE t.user_id = ? AND t.license_type_id = ? AND t.is_completed = 1
            ORDER BY t.start_time DESC
            """;
            
        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, userId);
            stmt.setInt(2, licenseTypeId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Test test = new Test();
                    test.setId(rs.getInt("id"));
                    test.setUserId(rs.getInt("user_id"));
                    test.setLicenseTypeId(rs.getInt("license_type_id"));
                    test.setStartTime(rs.getTimestamp("start_time").toLocalDateTime());
                    test.setEndTime(rs.getTimestamp("end_time").toLocalDateTime());
                    test.setScore(rs.getDouble("score"));
                    test.setTotalQuestions(rs.getInt("total_questions"));
                    test.setCorrectAnswers(rs.getInt("correct_answers"));
                    test.setCompleted(rs.getBoolean("is_completed"));
                    test.setLicenseCode(rs.getString("license_code"));
                    tests.add(test);
                }
            }
        }
        return tests;
    }

    public Test startTest(int userId, int licenseTypeId) throws SQLException {
        Test test = new Test();
        test.setUserId(userId);
        test.setLicenseTypeId(licenseTypeId);
        test.setStartTime(LocalDateTime.now());
        
        String insertTestQuery = "INSERT INTO tests (user_id, license_type_id, start_time) VALUES (?, ?, ?)";
        
        try {
            conn.setAutoCommit(false);
            
            try (PreparedStatement stmt = conn.prepareStatement(insertTestQuery, Statement.RETURN_GENERATED_KEYS)) {
                stmt.setInt(1, userId);
                stmt.setInt(2, licenseTypeId);
                stmt.setTimestamp(3, Timestamp.valueOf(test.getStartTime()));
                
                stmt.executeUpdate();
                
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        test.setId(rs.getInt(1));
                    }
                }
            }
            
            // Select and add questions to test
            selectQuestionsForTest(test);
            
            conn.commit();
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(true);
        }
        
        return test;
    }

    private void selectQuestionsForTest(Test test) throws SQLException {
        // Logic to select questions based on license type
        String[] queries;
        String licenseCode = getLicenseCode(test.getLicenseTypeId());
        
        if ("B".equals(licenseCode)) {
            queries = getBLicenseQueries();
        } else {
            queries = getOtherLicenseQueries(licenseCode);
        }

        String insertQuestionQuery = "INSERT INTO test_questions (test_id, question_id) VALUES (?, ?)";
        try (PreparedStatement insertStmt = conn.prepareStatement(insertQuestionQuery)) {
            for (String query : queries) {
                try (PreparedStatement selectStmt = conn.prepareStatement(query)) {
                    selectStmt.setInt(1, test.getLicenseTypeId());
                    ResultSet rs = selectStmt.executeQuery();
                    
                    while (rs.next()) {
                        insertStmt.setInt(1, test.getId());
                        insertStmt.setInt(2, rs.getInt("id"));
                        insertStmt.executeUpdate();
                    }
                }
            }
        }
    }

    private String getLicenseCode(int licenseTypeId) throws SQLException {
        String query = "SELECT code FROM license_types WHERE id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, licenseTypeId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("code");
                }
            }
        }
        return "";
    }

    private String[] getBLicenseQueries() {
        return new String[] {
            // 8 câu quy định chung
            """
            SELECT q.id FROM questions q 
            JOIN categories c ON q.category_id = c.id 
            JOIN license_questions lq ON q.id = lq.question_id 
            WHERE lq.license_type_id = ? 
            AND (c.name LIKE '%quy định%' OR c.name LIKE '%quy tắc%')
            ORDER BY RAND() LIMIT 8
            """,
            // 1 câu điểm liệt
            """
            SELECT q.id FROM questions q 
            JOIN license_questions lq ON q.id = lq.question_id 
            WHERE lq.license_type_id = ? AND q.is_critical = true
            ORDER BY RAND() LIMIT 1
            """,
            // 1 câu văn hóa và PCCC
            """
            SELECT q.id FROM questions q 
            JOIN categories c ON q.category_id = c.id 
            JOIN license_questions lq ON q.id = lq.question_id 
            WHERE lq.license_type_id = ? 
            AND (c.name LIKE '%văn hóa%' OR c.name LIKE '%PCCC%')
            ORDER BY RAND() LIMIT 1
            """,
            // 1 câu kỹ thuật lái
            """
            SELECT q.id FROM questions q 
            JOIN categories c ON q.category_id = c.id 
            JOIN license_questions lq ON q.id = lq.question_id 
            WHERE lq.license_type_id = ? 
            AND c.name LIKE '%kỹ thuật lái%'
            ORDER BY RAND() LIMIT 1
            """
        };
    }

    private String[] getOtherLicenseQueries(String licenseCode) {
        String baseQuery = """
            WITH LimitedPool AS (
                SELECT q.* FROM questions q
                JOIN license_questions lq ON q.id = lq.question_id
                JOIN license_types lt ON lq.license_type_id = lt.id
                WHERE lt.code = '""" + licenseCode + "')";
                
        return new String[] {
            // 8 câu biển báo
            baseQuery + """
            SELECT q.id FROM LimitedPool q
            JOIN categories c ON q.category_id = c.id
            WHERE c.name LIKE '%báo hiệu%'
            ORDER BY RAND() LIMIT 8
            """,
            // 6 câu sa hình
            baseQuery + """
            SELECT q.id FROM LimitedPool q
            JOIN categories c ON q.category_id = c.id
            WHERE c.name LIKE '%sa hình%'
            ORDER BY RAND() LIMIT 6
            """
        };
    }

    public void submitTest(Test test, Map<Integer, Integer> userAnswers) throws SQLException {
        try {
            conn.setAutoCommit(false);
            
            // Insert user answers
            String insertAnswerQuery = "INSERT INTO test_answers (test_id, question_id, answer_id) VALUES (?, ?, ?)";
            try (PreparedStatement stmt = conn.prepareStatement(insertAnswerQuery)) {
                for (Map.Entry<Integer, Integer> entry : userAnswers.entrySet()) {
                    stmt.setInt(1, test.getId());
                    stmt.setInt(2, entry.getKey());
                    stmt.setInt(3, entry.getValue());
                    stmt.executeUpdate();
                }
            }
            
            // Calculate score and update test
            int score = calculateScore(test.getId(), userAnswers);
            boolean passed = checkIfPassed(test.getId(), score);
            
            String updateTestQuery = """
                UPDATE tests 
                SET end_time = ?, score = ?, completed = ?
                WHERE id = ?
                """;
                
            try (PreparedStatement stmt = conn.prepareStatement(updateTestQuery)) {
                stmt.setTimestamp(1, Timestamp.valueOf(LocalDateTime.now()));
                stmt.setInt(2, score);
                stmt.setBoolean(3, passed);
                stmt.setInt(4, test.getId());
                stmt.executeUpdate();
            }
            
            conn.commit();
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(true);
        }
    }

    private int calculateScore(int testId, Map<Integer, Integer> userAnswers) throws SQLException {
        int correctAnswers = 0;
        String query = """
            SELECT q.id, a.is_correct 
            FROM test_questions tq
            JOIN questions q ON tq.question_id = q.id
            JOIN answers a ON a.question_id = q.id
            WHERE tq.test_id = ? AND a.id = ?
            """;
            
        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            for (Map.Entry<Integer, Integer> entry : userAnswers.entrySet()) {
                stmt.setInt(1, testId);
                stmt.setInt(2, entry.getValue());
                
                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next() && rs.getBoolean("is_correct")) {
                        correctAnswers++;
                    }
                }
            }
        }
        
        return correctAnswers;
    }

    private boolean checkIfPassed(int testId, int score) throws SQLException {
        // Get minimum required score for the license type
        String query = """
            SELECT lt.pass_score, COUNT(q.id) as total_questions
            FROM tests t
            JOIN license_types lt ON t.license_type_id = lt.id
            JOIN test_questions tq ON t.id = tq.test_id
            JOIN questions q ON tq.question_id = q.id
            WHERE t.id = ?
            GROUP BY lt.pass_score
            """;
            
        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, testId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    int passScore = rs.getInt("pass_score");
                    int totalQuestions = rs.getInt("total_questions");
                    return (score * 100 / totalQuestions) >= passScore;
                }
            }
        }
        
        return false;
    }

    public TestStats getTestStats(int userId, int licenseTypeId) throws SQLException {
        TestStats stats = new TestStats();
        String query = """
            SELECT 
                COUNT(*) as total_tests,
                SUM(CASE WHEN completed = true THEN 1 ELSE 0 END) as passed_tests,
                AVG(score) as avg_score,
                MAX(score) as highest_score
            FROM tests
            WHERE user_id = ? AND license_type_id = ?
            """;
            
        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, userId);
            stmt.setInt(2, licenseTypeId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    stats.setTotalTests(rs.getInt("total_tests"));
                    stats.setPassedTests(rs.getInt("passed_tests"));
                    stats.setAverageScore(rs.getDouble("avg_score"));
                    stats.setHighestScore(rs.getInt("highest_score"));
                }
            }
        }
        
        return stats;
    }
} 