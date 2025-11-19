package com.drivingapp.controller;

import com.drivingapp.model.Test;
import com.drivingapp.model.TestStats;
import com.drivingapp.service.TestService;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public class TestController {
    private final TestService testService;

    public TestController() throws SQLException {
        this.testService = new TestService();
    }

    public List<Test> getTestHistory(int userId, int licenseTypeId) throws SQLException {
        return testService.getTestHistory(userId, licenseTypeId);
    }

    public Test startTest(int userId, int licenseTypeId) throws SQLException {
        return testService.startTest(userId, licenseTypeId);
    }

    public void submitTest(Test test, Map<Integer, Integer> userAnswers) throws SQLException {
        testService.submitTest(test, userAnswers);
    }

    public TestStats getTestStats(int userId, int licenseTypeId) throws SQLException {
        return testService.getTestStats(userId, licenseTypeId);
    }
} 