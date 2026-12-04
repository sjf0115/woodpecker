package com.woodpecker.connector.plugin;

import com.woodpecker.connector.api.*;

/**
 * ClickHouse 连接器工厂（移植自 profile-platform）。
 * 插件名由 SPI 注册文件指定为 clickhouse。
 */
public class ClickHouseConnectorFactory extends AbstractJdbcConnectorFactory {

    @Override
    public ParameterConverter getConnectorParameterConverter() {
        return new ClickHouseParameterConverter();
    }

    @Override
    public Dialect getDialect() {
        return new ClickHouseDialect();
    }

    @Override
    public Connector getConnector() {
        return new ClickHouseConnector(getDataSourceClient());
    }

    @Override
    public Executor getExecutor() {
        return new ClickHouseExecutor(getDataSourceClient());
    }

    @Override
    public ConfigBuilder getConfigBuilder() {
        return new ClickHouseConfigBuilder();
    }

    @Override
    public TypeConverter getTypeConverter() {
        return new ClickHouseTypeConverter();
    }
}
