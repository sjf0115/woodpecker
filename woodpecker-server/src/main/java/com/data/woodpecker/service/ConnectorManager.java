package com.data.woodpecker.service;

import com.data.woodpecker.entity.DataSource;
import com.data.woodpecker.mapper.DataSourceMapper;
import com.woodpecker.connector.api.ConnectorFactory;
import com.woodpecker.spi.PluginLoader;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Connector 管理器（config-JSON 模型）：
 * 1. 通过 SPI PluginLoader 按数据源类型（hive/mysql/clickhouse 等）加载 ConnectorFactory；
 * 2. 数据源 config 字段即 Connector 所需的 dataSourceParam JSON，直接返回。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ConnectorManager {

    private final DataSourceMapper dataSourceMapper;

    private final PluginLoader<ConnectorFactory> pluginLoader = PluginLoader.getPluginLoader(ConnectorFactory.class);

    /**
     * 根据数据源业务ID加载数据源记录
     */
    public DataSource getDataSource(String datasourceId) {
        DataSource dataSource = dataSourceMapper.selectByDatasourceId(datasourceId);
        if (dataSource == null) {
            throw new IllegalArgumentException("数据源不存在: " + datasourceId);
        }
        return dataSource;
    }

    /**
     * 按类型编码获取 ConnectorFactory（插件名即 datasource_type，如 hive/mysql/clickhouse）
     */
    public ConnectorFactory getConnectorFactory(String typeCode) {
        if (typeCode == null || !pluginLoader.hasPlugin(typeCode)) {
            throw new IllegalArgumentException("不支持的数据源类型: " + typeCode
                    + "，当前支持: " + pluginLoader.getSupportedPlugins());
        }
        return pluginLoader.getOrCreatePlugin(typeCode);
    }

    /**
     * 根据数据源业务ID获取 ConnectorFactory
     */
    public ConnectorFactory getConnectorFactoryByDatasourceId(String datasourceId) {
        return getConnectorFactory(getDataSource(datasourceId).getDatasourceType());
    }

    /**
     * 数据源 config 即 Connector 所需的 dataSourceParam JSON，直接返回。
     */
    public String buildDataSourceParam(String datasourceId) {
        return getDataSource(datasourceId).getConfig();
    }
}
