package com.drivingapp.service;

import com.drivingapp.config.DatabaseConnection;
import com.drivingapp.model.UserStats;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.sql.DataSource;

public class DashboardService {
    private final DataSource dataSource;

    public DashboardService() {
        this.dataSource = DatabaseConnection.getDataSource();
    }

    public Connection getConnection() throws SQLException {
        return dataSource.getConnection();
    }

} 