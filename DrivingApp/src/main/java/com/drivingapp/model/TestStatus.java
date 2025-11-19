package com.drivingapp.model;

/**
 * Enum representing the possible states of a test
 */
public enum TestStatus {
    CREATED,      // Test has been created but not started
    IN_PROGRESS,  // Test is currently being taken
    COMPLETED,    // Test has been completed
    PASSED,       // Test has been passed
    FAILED,       // Test has been failed
    CANCELLED     // Test was cancelled
} 