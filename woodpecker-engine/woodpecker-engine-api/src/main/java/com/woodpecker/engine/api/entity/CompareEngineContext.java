package com.woodpecker.engine.api.entity;

import com.woodpecker.engine.api.ConnectorProvider;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 对比引擎执行上下文：引擎执行所需的全部输入。
 *
 * 不携带具体 Dialect/Executor，由引擎通过 ConnectorProvider 按需获取，
 * 因此接口对后续异构数据源对比零改动。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CompareEngineContext {

    /** 数据源资源提供者（server 层实现） */
    private ConnectorProvider connectorProvider;

    /** A 侧数据源业务ID */
    private String sourceDatasourceId;

    /** B 侧数据源业务ID */
    private String targetDatasourceId;

    /** 对比配置 */
    private CompareScriptConfig config;

    /** Diff 明细最大行数 */
    @Builder.Default
    private int detailLimit = 1000;
}
