package com.woodpecker.common.utils;

import com.woodpecker.common.config.Config;
import com.woodpecker.common.datasource.jdbc.JdbcDataSourceManager;
import com.woodpecker.common.exception.WoodpeckerException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Map;
import java.util.Properties;

public class ConnectionUtils {

    public static Connection getConnection(Config config) throws WoodpeckerException {
        Logger logger = LoggerFactory.getLogger(ConnectionUtils.class);
        return getConnection(config, logger);
    }

    public static Connection getConnection(Map<String,Object> configMap) throws WoodpeckerException {
        Logger logger = LoggerFactory.getLogger(ConnectionUtils.class);
        return getConnection(configMap, logger);
    }

    public static Connection getConnection(Config config, Logger logger) throws WoodpeckerException {
        return getConnection(config.configMap(), logger);
    }

    public static Connection getConnection(Properties properties) {
        Logger logger = LoggerFactory.getLogger(ConnectionUtils.class);
        return getConnection(properties, logger);
    }

    public static Connection getConnection(Map<String,Object> configMap, Logger logger) throws WoodpeckerException {
        try {
            DataSource dataSource = JdbcDataSourceManager.getInstance().getDataSource(configMap);
            if (dataSource != null) {
                Connection connection = dataSource.getConnection();
                logger.info("get connection success : {}",  configMap.get("url") + "[username=" + configMap.get("user") + "]");
                return connection;
            } else {
                logger.error("get datasource error");
                throw new WoodpeckerException("can not get datasource");
            }
        } catch (SQLException exception) {
            logger.error("get connection error :", exception);
            throw new WoodpeckerException(exception);
        }
    }

    public static Connection getConnection(Properties properties,Logger logger) throws WoodpeckerException {
        try {
            DataSource dataSource = JdbcDataSourceManager.getInstance().getDataSource(properties);
            if (dataSource != null) {
                Connection connection = dataSource.getConnection();
                logger.info("get connection success : {}", properties.get("url") + "[username=" + properties.get("user") + "]");
                return connection;
            } else {
                logger.error("get datasource error");
                throw new WoodpeckerException("can not get datasource");
            }
        } catch (SQLException exception) {
            logger.error("get connection error :", exception);
            throw new WoodpeckerException(exception);
        }
    }
}
