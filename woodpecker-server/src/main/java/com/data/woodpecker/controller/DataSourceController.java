package com.data.woodpecker.controller;

import com.data.woodpecker.common.Result;
import com.data.woodpecker.converter.DataSourceConverter;
import com.data.woodpecker.dto.DataSourceDTO;
import com.data.woodpecker.dto.DataSourceParam;
import com.data.woodpecker.dto.DataSourceRequest;
import com.data.woodpecker.entity.DataSource;
import com.data.woodpecker.service.DataSourceService;
import com.data.woodpecker.vo.DataSourceVO;
import com.data.woodpecker.vo.Item;
import com.woodpecker.common.datasource.jdbc.entity.DatabaseInfo;
import com.woodpecker.common.datasource.jdbc.entity.TableColumnInfo;
import com.woodpecker.common.datasource.jdbc.entity.TableInfo;
import com.woodpecker.common.param.ConnectorResponse;
import com.woodpecker.common.param.TestConnectionRequestParam;
import com.woodpecker.common.utils.JSONUtils;
import com.woodpecker.common.utils.StringUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Objects;

/**
 * 数据源管理（移植自 profile-platform，鉴权已移除，统一 Result 包装）。
 */
@Slf4j
@RestController
@RequestMapping("/api/datasource")
@RequiredArgsConstructor
public class DataSourceController {

    private final DataSourceService dataSourceService;

    /**
     * 测试连接
     */
    @PostMapping("/test")
    public Result<String> testConnection(@RequestBody TestConnectionRequestParam param) {
        log.info("数据源请求测试连接: {}", JSONUtils.toJsonString(param));
        ConnectorResponse response = dataSourceService.testConnect(param);
        if (response == null) {
            return Result.error("连接器无响应");
        }
        boolean isSuccess = response.getStatus() != null
                && response.getStatus().isSuccess()
                && Boolean.TRUE.equals(response.getResult());
        if (isSuccess) {
            return Result.success("数据源测试连接成功");
        }
        String errorMsg = StringUtils.isEmpty(response.getErrorMsg())
                ? "数据源测试连接失败"
                : response.getErrorMsg();
        return Result.error(errorMsg);
    }

    /**
     * 数据源列表
     */
    @PostMapping("/list")
    public Result<List<DataSourceVO>> getList(@RequestBody DataSourceParam param) {
        log.info("请求查询数据源列表：{}", JSONUtils.toJsonString(param));
        DataSource dataSource = DataSourceConverter.param2do(param);
        List<DataSourceDTO> dtos = dataSourceService.getList(dataSource);
        return Result.success(DataSourceConverter.dto2voList(dtos));
    }

    /**
     * 数据源详情
     */
    @GetMapping("/{datasourceId}/detail")
    public Result<DataSourceVO> getDetail(@PathVariable("datasourceId") String datasourceId) {
        log.info("请求查询数据源 {} 详细信息", datasourceId);
        DataSourceDTO dto = dataSourceService.getDetail(datasourceId);
        if (dto == null) {
            return Result.error("数据源不存在");
        }
        return Result.success(DataSourceConverter.dto2vo(dto));
    }

    /**
     * 创建数据源
     */
    @PostMapping
    public Result<DataSourceVO> create(@RequestBody DataSourceRequest request) {
        log.info("请求创建数据源：{}", JSONUtils.toJsonString(request));
        try {
            DataSourceDTO dto = dataSourceService.create(request);
            return Result.success(DataSourceConverter.dto2vo(dto));
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 更新数据源
     */
    @PutMapping("/{datasourceId}")
    public Result<Integer> update(@PathVariable("datasourceId") String datasourceId,
                                  @RequestBody DataSourceRequest request) {
        log.info("请求更新数据源 {}：{}", datasourceId, JSONUtils.toJsonString(request));
        try {
            int result = dataSourceService.update(datasourceId, request);
            return result > 0 ? Result.success(result) : Result.error("修改数据源失败");
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 更新数据源状态（启用/停用）
     */
    @PutMapping("/{datasourceId}/status")
    public Result<Integer> updateStatus(@PathVariable("datasourceId") String datasourceId,
                                        @RequestParam Integer status) {
        log.info("请求更新数据源 {} 状态为：{}", datasourceId, status);
        try {
            return Result.success(dataSourceService.updateStatus(datasourceId, status));
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 删除数据源
     */
    @DeleteMapping("/{datasourceId}")
    public Result<Integer> delete(@PathVariable("datasourceId") String datasourceId) {
        log.info("请求删除数据源：{}", datasourceId);
        try {
            int result = dataSourceService.delete(datasourceId);
            return result > 0 ? Result.success(result) : Result.error("删除数据源失败");
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取指定插件类型的动态表单配置
     */
    @GetMapping("/config/{type}")
    public Result<String> getConfigJson(@PathVariable("type") String type) {
        log.info("请求指定插件类型的配置: {}", type);
        try {
            return Result.success(dataSourceService.getConfigJson(type));
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取所有支持的插件类型
     */
    @GetMapping("/type/list")
    public Result<List<Item>> getConnectorTypeList() {
        log.info("请求获取插件类型");
        return Result.success(dataSourceService.getConnectorTypeList());
    }

    /**
     * 获取数据库列表
     */
    @GetMapping("/{dataSourceId}/databases")
    public Result<List<DatabaseInfo>> getDatabases(@PathVariable("dataSourceId") String dataSourceId) {
        try {
            List<DatabaseInfo> databases = dataSourceService.getDatabaseList(dataSourceId);
            if (Objects.isNull(databases) || databases.isEmpty()) {
                return Result.error("没有获取到数据库");
            }
            return Result.success(databases);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取数据表列表
     */
    @GetMapping("/{dataSourceId}/{database}/tables")
    public Result<List<TableInfo>> getTables(@PathVariable("dataSourceId") String dataSourceId,
                                             @PathVariable("database") String database) {
        try {
            List<TableInfo> tables = dataSourceService.getTableList(dataSourceId, database);
            if (Objects.isNull(tables) || tables.isEmpty()) {
                return Result.error("没有获取到数据表");
            }
            return Result.success(tables);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取数据列
     */
    @GetMapping("/{dataSourceId}/{database}/{table}/columns")
    public Result<TableColumnInfo> getColumns(@PathVariable("dataSourceId") String dataSourceId,
                                              @PathVariable("database") String database,
                                              @PathVariable("table") String table) {
        try {
            TableColumnInfo columns = dataSourceService.getColumnList(dataSourceId, database, table);
            if (Objects.isNull(columns) || columns.getColumns() == null || columns.getColumns().isEmpty()) {
                return Result.error("没有获取到数据列");
            }
            return Result.success(columns);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取数据表分区（仅 Hive，非分区表返回空列表）
     */
    @GetMapping("/{dataSourceId}/{database}/{table}/partitions")
    public Result<List<String>> getPartitions(@PathVariable("dataSourceId") String dataSourceId,
                                              @PathVariable("database") String database,
                                              @PathVariable("table") String table) {
        try {
            return Result.success(dataSourceService.getPartitionList(dataSourceId, database, table));
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }
}
