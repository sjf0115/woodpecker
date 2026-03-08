package com.woodpecker.connector.api;

import com.woodpecker.spi.SPI;

@SPI
public interface ConnectorFactory {

    String getCategory();

    Connector getConnector();

    ResponseConverter getResponseConverter();

    Dialect getDialect();

    ParameterConverter getConnectorParameterConverter();

    Executor getExecutor();

    TypeConverter getTypeConverter();

    ConfigBuilder getConfigBuilder();

    DataSourceClient getDataSourceClient();

    StatementSplitter getStatementSplitter();

    StatementParser getStatementParser();

    MetricScript getMetricScript();

    default Boolean showInFrontend() {
        return true;
    }
}
