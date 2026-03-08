package com.woodpecker.common.datasource.jdbc;

import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.ConcurrentHashMap;

/**
 * JdbcDataSourceManager
 */
@Slf4j
public class JdbcExecutorClientManager {

    private final ConcurrentHashMap<String, JdbcExecutorClient> clientMap = new ConcurrentHashMap<>();

    private static final class Singleton {
        private static final JdbcExecutorClientManager INSTANCE = new JdbcExecutorClientManager();
    }

    public static JdbcExecutorClientManager getInstance() {
        return Singleton.INSTANCE;
    }

    public JdbcExecutorClient getExecutorClient(BaseJdbcDataSourceInfo baseJdbcDataSourceInfo) {
        if (baseJdbcDataSourceInfo == null) {
            return null;
        }

        JdbcExecutorClient jdbcExecutorClient = clientMap.get(baseJdbcDataSourceInfo.getUniqueKey());

        if (jdbcExecutorClient == null) {
            jdbcExecutorClient = new JdbcExecutorClient(baseJdbcDataSourceInfo);
            clientMap.put(baseJdbcDataSourceInfo.getUniqueKey(), jdbcExecutorClient);
        }

        return jdbcExecutorClient;
    }
}
