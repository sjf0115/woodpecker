package com.woodpecker.connector.api;

import com.woodpecker.common.datasource.jdbc.BaseJdbcDataSourceInfo;
import com.woodpecker.common.exception.WoodpeckerException;
import org.slf4j.Logger;
import org.springframework.jdbc.core.JdbcTemplate;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Map;
import java.util.Properties;

public interface DataSourceClient {

    DataSource getDataSource(BaseJdbcDataSourceInfo baseJdbcDataSourceInfo) throws SQLException;

    DataSource getDataSource(Map<String,Object> configMap) throws SQLException;

    DataSource getDataSource(Properties properties) throws SQLException;

    Connection getConnection(BaseJdbcDataSourceInfo baseJdbcDataSourceInfo) throws SQLException;

    Connection getConnection(Map<String,Object> configMap) throws SQLException;

    Connection getConnection(Map<String,Object> configMap, Logger logger) throws WoodpeckerException;

    Connection getConnection(Properties properties) throws SQLException;

    JdbcTemplate getJdbcTemplate(BaseJdbcDataSourceInfo baseJdbcDataSourceInfo) throws SQLException;
}
