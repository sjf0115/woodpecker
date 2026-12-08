package com.woodpecker.engine.api;

import com.woodpecker.engine.api.entity.ConnectorCapability;

/**
 * 数据源资源提供者 SPI：引擎层获取数据源能力（类型/连接参数/Dialect/Executor）的唯一通道。
 *
 * 由 server 层实现（ConnectorManager），引擎层按需取任意数据源的资源，
 * 接口本身不预设 A/B 同源，对后续异构数据源对比天然免疫。
 */
public interface ConnectorProvider {

    /**
     * 按数据源业务ID获取该数据源的执行能力
     */
    ConnectorCapability getCapability(String datasourceId);
}
