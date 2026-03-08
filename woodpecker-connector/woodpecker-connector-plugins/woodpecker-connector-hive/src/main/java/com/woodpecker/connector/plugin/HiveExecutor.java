package com.woodpecker.connector.plugin;

import com.woodpecker.common.datasource.jdbc.BaseJdbcDataSourceInfo;
import com.woodpecker.common.datasource.jdbc.utils.HiveSqlUtils;
import com.woodpecker.common.entity.ListWithQueryColumn;
import com.woodpecker.connector.api.DataSourceClient;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.Map;

public class HiveExecutor extends BaseJdbcExecutor {

    public HiveExecutor(DataSourceClient dataSourceClient) {
        super(dataSourceClient);
    }

    @Override
    public BaseJdbcDataSourceInfo getDatasourceInfo(Map<String,String> param) {
        return new HiveDataSourceInfo(param);
    }

    @Override
    protected ListWithQueryColumn query(JdbcTemplate jdbcTemplate, String sql, int limit) {
        return HiveSqlUtils.query(jdbcTemplate, sql, limit);
    }
}
