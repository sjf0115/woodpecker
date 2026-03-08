package com.woodpecker.connector.plugin;

import com.woodpecker.connector.api.*;

public class HiveConnectorFactory extends AbstractJdbcConnectorFactory {

    @Override
    public ParameterConverter getConnectorParameterConverter() {
        return new HiveParameterConverter();
    }

    @Override
    public Dialect getDialect() {
        return new HiveDialect();
    }

    @Override
    public Connector getConnector() {
        return new HiveConnector(getDataSourceClient());
    }

    @Override
    public Executor getExecutor() {
        return new HiveExecutor(getDataSourceClient());
    }

    @Override
    public ConfigBuilder getConfigBuilder() {
        return new HiveConfigBuilder();
    }

    @Override
    public MetricScript getMetricScript() {
        return new HiveMetricScript();
    }

    @Override
    public DataSourceClient getDataSourceClient() {
        return new HiveDataSourceClient();
    }
}
