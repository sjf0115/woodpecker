package com.woodpecker.engine.api.entity;

import com.woodpecker.connector.api.Dialect;
import com.woodpecker.connector.api.Executor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 单个数据源的执行能力：类型、连接参数 JSON、方言、执行器。
 * 由 server 层 ConnectorProvider 组装，引擎层据此组装方言 SQL 并路由执行。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConnectorCapability {

    /** 数据源类型编码（mysql/hive/clickhouse 等，即 connector 插件名） */
    private String type;

    /** Connector 所需的 dataSourceParam JSON */
    private String dataSourceParam;

    /** 该数据源的方言（SQL 组装依据） */
    private Dialect dialect;

    /** 该数据源的执行器（单源原子执行） */
    private Executor executor;
}
