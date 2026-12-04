package com.woodpecker.connector.plugin;

import com.woodpecker.common.datasource.jdbc.BaseJdbcDataSourceInfo;
import com.woodpecker.connector.api.DataSourceClient;

import java.util.Map;

/**
 * ClickHouse 执行器（移植自 profile-platform）
 */
public class ClickHouseExecutor extends BaseJdbcExecutor {

    public ClickHouseExecutor(DataSourceClient dataSourceClient) {
        super(dataSourceClient);
    }

    @Override
    public BaseJdbcDataSourceInfo getDatasourceInfo(Map<String, String> param) {
        return new ClickHouseDataSourceInfo(param);
    }
}
