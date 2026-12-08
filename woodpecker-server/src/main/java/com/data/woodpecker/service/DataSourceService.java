package com.data.woodpecker.service;

import com.data.woodpecker.converter.DataSourceConverter;
import com.data.woodpecker.dto.DataSourceDTO;
import com.data.woodpecker.dto.DataSourceRequest;
import com.data.woodpecker.entity.DataSource;
import com.data.woodpecker.entity.User;
import com.data.woodpecker.mapper.DataSourceMapper;
import com.data.woodpecker.utils.ContextHolder;
import com.data.woodpecker.vo.Item;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.woodpecker.common.datasource.jdbc.entity.DatabaseInfo;
import com.woodpecker.common.datasource.jdbc.entity.TableColumnInfo;
import com.woodpecker.common.datasource.jdbc.entity.TableInfo;
import com.woodpecker.common.enums.ModelType;
import com.woodpecker.common.enums.SourceType;
import com.woodpecker.common.enums.Status;
import com.woodpecker.common.exception.WoodpeckerException;
import com.woodpecker.common.param.ConnectorResponse;
import com.woodpecker.common.param.GetColumnsRequestParam;
import com.woodpecker.common.param.GetDatabasesRequestParam;
import com.woodpecker.common.param.GetPartitionsRequestParam;
import com.woodpecker.common.param.GetTablesRequestParam;
import com.woodpecker.common.param.TestConnectionRequestParam;
import com.woodpecker.common.utils.IDGenerator;
import com.woodpecker.common.utils.JSONUtils;
import com.woodpecker.connector.api.ConnectorFactory;
import com.woodpecker.spi.PluginLoader;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * 数据源服务（移植自 profile-platform）。
 * 采用 config-JSON 模型；鉴权/用户/资源授权已移除，创建人/负责人使用固定默认用户。
 * 库/表/列/分区通过 SPI Connector 实时查询。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DataSourceService {

    private static final Gson gson = new GsonBuilder().create();

    // 鉴权已移除，创建人/负责人使用固定默认用户
    private static final String DEFAULT_USER = "system";

    private final DataSourceMapper dataSourceMapper;

    private final PluginLoader<ConnectorFactory> pluginLoader = PluginLoader.getPluginLoader(ConnectorFactory.class);

    /**
     * 测试连通性
     */
    public ConnectorResponse testConnect(TestConnectionRequestParam param) {
        ConnectorFactory connectorFactory = pluginLoader.getOrCreatePlugin(param.getType());
        return connectorFactory.getConnector().testConnect(param);
    }

    /**
     * 根据查询条件获取数据源列表
     */
    public List<DataSourceDTO> getList(DataSource dataSource) {
        dataSource.setWorkspaceId(ContextHolder.getWorkspaceId());
        List<DataSource> dataSources = dataSourceMapper.selectByParams(dataSource);
        log.info("根据查询条件获取 {} 个数据源", dataSources == null ? 0 : dataSources.size());
        return DataSourceConverter.do2dtoList(dataSources);
    }

    /**
     * 根据数据源业务ID获取详细信息
     */
    public DataSourceDTO getDetail(String dataSourceId) {
        DataSource dataSource = dataSourceMapper.selectByDatasourceId(dataSourceId);
        if (dataSource == null) {
            throw new WoodpeckerException("数据源不存在");
        }
        return DataSourceConverter.do2dto(dataSource);
    }

    /**
     * 创建数据源
     */
    public DataSourceDTO create(DataSourceRequest request) {
        if (StringUtils.isBlank(request.getDatasourceName())) {
            throw new WoodpeckerException("数据源名称不能为空");
        }
        if (StringUtils.isBlank(request.getDatasourceType())) {
            throw new WoodpeckerException("数据源类型不能为空");
        }
        Long workspaceId = ContextHolder.getWorkspaceId();
        List<DataSource> existing = dataSourceMapper.selectByDatasourceName(request.getDatasourceName(), workspaceId);
        if (existing != null && !existing.isEmpty()) {
            throw new WoodpeckerException("数据源已经存在，不允许重复添加");
        }
        String datasourceId = IDGenerator.getInstance().generate(ModelType.DATASOURCE);
        if (dataSourceMapper.selectByDatasourceId(datasourceId) != null) {
            log.error("数据源ID [{}] 已经存在，不允许重复创建", datasourceId);
            throw new WoodpeckerException("数据源ID已经存在，不允许重复添加");
        }

        String currentUser = currentUsername();
        DataSource dataSource = DataSourceConverter.request2do(request);
        dataSource.setWorkspaceId(workspaceId);
        dataSource.setDatasourceId(datasourceId);
        dataSource.setStatus(Status.ENABLE.getCode());
        dataSource.setSourceType(SourceType.CUSTOM.getCode());
        dataSource.setOwner(StringUtils.isNotBlank(request.getOwner()) ? request.getOwner() : currentUser);
        dataSource.setCreator(currentUser);
        dataSource.setModifier(currentUser);

        dataSourceMapper.insertSelective(dataSource);
        log.info("创建数据源成功：{}", JSONUtils.toJsonString(dataSource));
        return DataSourceConverter.do2dto(dataSource);
    }

    /**
     * 更新数据源
     */
    public int update(String datasourceId, DataSourceRequest request) {
        if (StringUtils.isBlank(request.getDatasourceName())) {
            throw new WoodpeckerException("数据源名称不能为空");
        }
        DataSource existing = dataSourceMapper.selectByDatasourceId(datasourceId);
        if (existing == null) {
            throw new WoodpeckerException("数据源不存在");
        }
        if (!Objects.equals(request.getDatasourceName(), existing.getDatasourceName())) {
            List<DataSource> dup = dataSourceMapper.selectByDatasourceName(request.getDatasourceName(), ContextHolder.getWorkspaceId());
            if (dup != null && !dup.isEmpty()) {
                throw new WoodpeckerException("数据源名称已存在");
            }
        }
        DataSource dataSource = DataSourceConverter.request2do(request);
        dataSource.setDatasourceId(datasourceId);
        dataSource.setModifier(currentUsername());
        return dataSourceMapper.updateByDataSourceIdSelective(dataSource);
    }

    /**
     * 更新数据源状态（启用/停用）
     */
    public int updateStatus(String datasourceId, Integer status) {
        DataSource dataSource = new DataSource();
        dataSource.setDatasourceId(datasourceId);
        dataSource.setStatus(status);
        dataSource.setModifier(currentUsername());
        return dataSourceMapper.updateByDataSourceIdSelective(dataSource);
    }

    /**
     * 删除数据源（内置数据源禁删）
     */
    public int delete(String dataSourceId) {
        DataSource dataSource = dataSourceMapper.selectByDatasourceId(dataSourceId);
        if (dataSource == null) {
            throw new WoodpeckerException("数据源不存在");
        }
        if (Objects.equals(dataSource.getSourceType(), SourceType.BUILT_IN.getCode())) {
            throw new WoodpeckerException("内置数据源不允许删除");
        }
        return dataSourceMapper.deleteByDatasourceId(dataSourceId);
    }

    /**
     * 根据插件类型获取动态表单配置
     */
    public String getConfigJson(String type) {
        String config = pluginLoader.getOrCreatePlugin(type).getConfigBuilder().build(false);
        log.info("根据插件类型 {} 获取展示配置: {}", type, config);
        return config;
    }

    /**
     * 获取所有支持的插件类型
     */
    public List<Item> getConnectorTypeList() {
        Set<String> connectorList = pluginLoader.getSupportedPlugins();
        List<Item> items = new ArrayList<>();
        connectorList.forEach(it -> {
            ConnectorFactory connectorFactory = pluginLoader.getOrCreatePlugin(it);
            if (connectorFactory.showInFrontend()) {
                items.add(new Item(it, it));
            }
        });
        log.info("获取所有支持的插件类型: {}", gson.toJson(items));
        return items;
    }

    /**
     * 根据数据源业务ID获取数据库列表
     */
    @SuppressWarnings("unchecked")
    public List<DatabaseInfo> getDatabaseList(String dataSourceId) {
        DataSourceDTO dataSource = getDetail(dataSourceId);
        try {
            GetDatabasesRequestParam param = new GetDatabasesRequestParam();
            param.setType(dataSource.getDatasourceType());
            param.setDataSourceParam(dataSource.getConfig());
            ConnectorFactory connectorFactory = pluginLoader.getOrCreatePlugin(param.getType());
            ConnectorResponse response = connectorFactory.getConnector().getDatabases(param);
            checkResponse(response, "获取数据库列表失败");
            List<DatabaseInfo> databases = (List<DatabaseInfo>) response.getResult();
            log.info("通过数据源 {} 获取数据库: {}", dataSourceId, JSONUtils.toJsonString(databases));
            return databases;
        } catch (SQLException e) {
            log.error("获取数据库失败: {}", dataSource.getDatasourceName(), e);
            throw new WoodpeckerException("获取数据库失败: " + e.getMessage());
        }
    }

    /**
     * 根据数据源业务ID和数据库获取数据表列表
     */
    @SuppressWarnings("unchecked")
    public List<TableInfo> getTableList(String dataSourceId, String database) {
        DataSourceDTO dataSource = getDetail(dataSourceId);
        try {
            GetTablesRequestParam param = new GetTablesRequestParam();
            param.setType(dataSource.getDatasourceType());
            param.setDataSourceParam(dataSource.getConfig());
            param.setDatabase(database);
            ConnectorFactory connectorFactory = pluginLoader.getOrCreatePlugin(param.getType());
            ConnectorResponse response = connectorFactory.getConnector().getTables(param);
            checkResponse(response, "获取数据表列表失败");
            List<TableInfo> tables = (List<TableInfo>) response.getResult();
            log.info("获取数据表列表成功: {}", gson.toJson(tables));
            return tables;
        } catch (SQLException e) {
            log.error("获取数据源 {} 下指定数据库 {} 数据表列表失败", dataSource.getDatasourceName(), database, e);
            throw new WoodpeckerException("获取数据表列表失败: " + e.getMessage());
        }
    }

    /**
     * 根据数据源业务ID、数据库和数据表获取数据列
     */
    public TableColumnInfo getColumnList(String dataSourceId, String database, String table) {
        DataSourceDTO dataSource = getDetail(dataSourceId);
        try {
            GetColumnsRequestParam param = new GetColumnsRequestParam();
            param.setType(dataSource.getDatasourceType());
            param.setDataSourceParam(dataSource.getConfig());
            param.setDataBase(database);
            param.setTable(table);
            ConnectorFactory connectorFactory = pluginLoader.getOrCreatePlugin(param.getType());
            ConnectorResponse response = connectorFactory.getConnector().getColumns(param);
            checkResponse(response, "获取数据列失败");
            TableColumnInfo columnInfo = (TableColumnInfo) response.getResult();
            log.info("获取数据列成功: {}", gson.toJson(columnInfo));
            return columnInfo;
        } catch (SQLException e) {
            log.error("获取数据源 {} 下指定数据库 {} 特定表 {} 的数据列失败", dataSource.getDatasourceName(), database, table, e);
            throw new WoodpeckerException("获取数据表列失败: " + e.getMessage());
        }
    }

    /**
     * 根据数据源业务ID、数据库和数据表获取分区（目前仅 Hive 支持，非分区表返回空列表）
     */
    @SuppressWarnings("unchecked")
    public List<String> getPartitionList(String dataSourceId, String database, String table) {
        DataSourceDTO dataSource = getDetail(dataSourceId);
        if (!"hive".equalsIgnoreCase(dataSource.getDatasourceType())) {
            return Collections.emptyList();
        }
        GetPartitionsRequestParam param = new GetPartitionsRequestParam();
        param.setType(dataSource.getDatasourceType());
        param.setDataSourceParam(dataSource.getConfig());
        param.setDatabase(database);
        param.setTable(table);
        ConnectorFactory connectorFactory = pluginLoader.getOrCreatePlugin(param.getType());
        ConnectorResponse response = connectorFactory.getConnector().getPartitions(param);
        if (response == null || response.getResult() == null) {
            return Collections.emptyList();
        }
        if (ConnectorResponse.Status.ERROR == response.getStatus()) {
            // 非分区表执行 SHOW PARTITIONS 会报错，视为无分区
            log.warn("get partitions failed, treat as non-partitioned table: {}", response.getErrorMsg());
            return Collections.emptyList();
        }
        return (List<String>) response.getResult();
    }

    private void checkResponse(ConnectorResponse response, String errorMessage) {
        if (response == null) {
            throw new WoodpeckerException(errorMessage + ": 连接器无响应");
        }
        if (ConnectorResponse.Status.ERROR == response.getStatus()) {
            throw new WoodpeckerException(errorMessage + ": " + response.getErrorMsg());
        }
    }

    /** 当前登录用户名（userId），未登录回退默认用户 */
    private String currentUsername() {
        User user = ContextHolder.getUser();
        if (user != null && StringUtils.isNotBlank(user.getUserId())) {
            return user.getUserId();
        }
        return DEFAULT_USER;
    }
}
