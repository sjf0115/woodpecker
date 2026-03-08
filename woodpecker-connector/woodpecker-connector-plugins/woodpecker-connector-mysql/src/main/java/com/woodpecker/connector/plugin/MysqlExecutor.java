package com.woodpecker.connector.plugin;

import com.woodpecker.common.datasource.jdbc.BaseJdbcDataSourceInfo;
import com.woodpecker.connector.api.DataSourceClient;

import java.util.Map;

public class MysqlExecutor extends BaseJdbcExecutor {

    public MysqlExecutor(DataSourceClient dataSourceClient) {
        super(dataSourceClient);
    }

    @Override
    public BaseJdbcDataSourceInfo getDatasourceInfo(Map<String,String> param) {
        return new MysqlDataSourceInfo(param);
    }
}
