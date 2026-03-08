package com.woodpecker.common.datasource.jdbc;

import org.springframework.jdbc.core.JdbcTemplate;

import java.sql.Connection;
import java.sql.SQLException;

public class JdbcExecutorClient {

    private final BaseJdbcDataSourceInfo baseJdbcDataSourceInfo;

    private final JdbcDataSourceManager jdbcDataSourceManager;

    public JdbcExecutorClient(BaseJdbcDataSourceInfo baseJdbcDataSourceInfo) {
        this.baseJdbcDataSourceInfo = baseJdbcDataSourceInfo;
        this.jdbcDataSourceManager = JdbcDataSourceManager.getInstance();
    }

    public Connection getConnection() throws SQLException {
        return jdbcDataSourceManager.getDataSource(baseJdbcDataSourceInfo).getConnection();
    }

    public JdbcTemplate getJdbcTemplate() throws SQLException {
        JdbcTemplate jdbcTemplate = new JdbcTemplate(jdbcDataSourceManager.getDataSource(baseJdbcDataSourceInfo));
        jdbcTemplate.setFetchSize(500);
        return jdbcTemplate;
    }
}
