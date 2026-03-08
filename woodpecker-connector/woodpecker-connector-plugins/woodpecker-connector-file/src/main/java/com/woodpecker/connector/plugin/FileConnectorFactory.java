package com.woodpecker.connector.plugin;

import com.woodpecker.connector.api.*;

public class FileConnectorFactory implements ConnectorFactory {

    @Override
    public String getCategory() {
        return "file";
    }

    @Override
    public Connector getConnector() {
        return new FileConnector();
    }

    @Override
    public ResponseConverter getResponseConverter() {
        return new FileResponseConverter();
    }

    @Override
    public Dialect getDialect() {
        return new FileDialect();
    }

    @Override
    public ParameterConverter getConnectorParameterConverter() {
        return new FileParameterConverter();
    }

    @Override
    public Executor getExecutor() {
        return new FileExecutor();
    }

    @Override
    public TypeConverter getTypeConverter() {
        return new FileTypeConverter();
    }

    @Override
    public ConfigBuilder getConfigBuilder() {
        return null;
    }

    @Override
    public DataSourceClient getDataSourceClient() {
        return null;
    }

    @Override
    public StatementSplitter getStatementSplitter() {
        return null;
    }

    @Override
    public StatementParser getStatementParser() {
        return null;
    }

    @Override
    public MetricScript getMetricScript() {
        return null;
    }

    @Override
    public Boolean showInFrontend() {
        return false;
    }
}
