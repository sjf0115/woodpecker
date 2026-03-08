package com.woodpecker.connector.plugin;

import com.woodpecker.common.datasource.jdbc.*;
import com.woodpecker.common.datasource.jdbc.utils.SqlUtils;
import com.woodpecker.common.entity.ListWithQueryColumn;
import com.woodpecker.common.param.ConnectorResponse;
import com.woodpecker.common.param.ExecuteRequestParam;
import com.woodpecker.common.utils.JSONUtils;
import com.woodpecker.connector.api.DataSourceClient;
import com.woodpecker.connector.api.Executor;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.jdbc.core.JdbcTemplate;

import java.sql.SQLException;
import java.util.Map;

public abstract class BaseJdbcExecutor implements Executor, IJdbcDataSourceInfo {

    private final DataSourceClient dataSourceClient;

    public BaseJdbcExecutor(DataSourceClient dataSourceClient) {
        this.dataSourceClient = dataSourceClient;
    }

    protected ListWithQueryColumn query(JdbcTemplate jdbcTemplate, String sql, int limit) {
        return SqlUtils.query(jdbcTemplate, sql, limit);
    }

    @Override
    public ConnectorResponse queryForPage(ExecuteRequestParam param) throws SQLException {
        ConnectorResponse.ConnectorResponseBuilder builder = ConnectorResponse.builder();
        String dataSourceParam = param.getDataSourceParam();

        Map<String,String> paramMap = JSONUtils.toMap(dataSourceParam);
        if (MapUtils.isEmpty(paramMap)) {
            throw new SQLException("jdbc datasource param is no validate");
        }
        JdbcTemplate jdbcTemplate = dataSourceClient.getJdbcTemplate(
                JdbcDataSourceInfoManager.getDatasourceInfo(dataSourceParam, getDatasourceInfo(paramMap)));

        String sql = param.getScript();
        if (StringUtils.isEmpty(sql)) {
            builder.status(ConnectorResponse.Status.ERROR);
            builder.errorMsg("execute script must not null");
        }

        builder.result(SqlUtils.queryForPage(jdbcTemplate, sql, param.getLimit(),
                param.getPageNumber(), param.getPageSize()));

        return builder.build();
    }

    @Override
    public ConnectorResponse queryForOne(ExecuteRequestParam param) throws SQLException {
        ConnectorResponse.ConnectorResponseBuilder builder = ConnectorResponse.builder();
        String dataSourceParam = param.getDataSourceParam();

        Map<String,String> paramMap = JSONUtils.toMap(dataSourceParam);
        if (MapUtils.isEmpty(paramMap)) {
            throw new SQLException("jdbc datasource param is no validate");
        }

        JdbcTemplate jdbcTemplate = dataSourceClient.getJdbcTemplate(
                JdbcDataSourceInfoManager.getDatasourceInfo(dataSourceParam, getDatasourceInfo(paramMap)));

        String sql = param.getScript() + " limit 1";
        if (StringUtils.isEmpty(sql)) {
            builder.status(ConnectorResponse.Status.ERROR);
            builder.errorMsg("execute script must not null");
        }

        builder.result(SqlUtils.queryForPage(jdbcTemplate, sql, param.getLimit(),
                param.getPageNumber(), param.getPageSize()));

        return builder.build();
    }

    @Override
    public ConnectorResponse queryForList(ExecuteRequestParam param) throws Exception {
        ConnectorResponse.ConnectorResponseBuilder builder = ConnectorResponse.builder();
        String dataSourceParam = param.getDataSourceParam();
        Map<String,String> paramMap = JSONUtils.toMap(dataSourceParam);
        if (MapUtils.isEmpty(paramMap)) {
            throw new SQLException("jdbc datasource param is no validate");
        }
        JdbcTemplate jdbcTemplate = dataSourceClient.getJdbcTemplate(
                JdbcDataSourceInfoManager.getDatasourceInfo(dataSourceParam, getDatasourceInfo(paramMap)));

        String sql = param.getScript();
        if (StringUtils.isEmpty(sql)) {
            builder.status(ConnectorResponse.Status.ERROR);
            builder.errorMsg("execute script must not null");
        }

        builder.result(query(jdbcTemplate, sql, 0));

        return builder.build();
    }
}
