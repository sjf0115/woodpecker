package com.woodpecker.connector.plugin;

import com.woodpecker.common.datasource.jdbc.BaseJdbcDataSourceInfo;

import java.util.Map;

/**
 * ClickHouse 数据源信息（移植自 profile-platform）
 */
public class ClickHouseDataSourceInfo extends BaseJdbcDataSourceInfo {

    public ClickHouseDataSourceInfo(Map<String, String> param) {
        super(param);
    }

    @Override
    public String getAddress() {
        return "jdbc:clickhouse" + "://" + getHost() + ":" + getPort();
    }

    @Override
    public String getDriverClass() {
        return "ru.yandex.clickhouse.ClickHouseDriver";
    }

    @Override
    public String getType() {
        return "clickhouse";
    }

    @Override
    protected String getSeparator() {
        return "?";
    }
}
