package com.woodpecker.engine.api;

import com.woodpecker.engine.api.entity.CompareEngineContext;
import com.woodpecker.engine.api.entity.CompareResult;

/**
 * 对比执行引擎 SPI。
 *
 * 职责边界：
 * - 引擎层负责对比计算语义：用目标数据源的 Dialect 组装该方言的对比 SQL，
 *   路由给对应数据源的 Executor 执行，并在引擎内完成 diff 指标计算；
 * - 引擎层不持有 JDBC 连接、不感知任务状态与落库（由 server 层负责）；
 * - Connector Executor 只做单数据源原子执行，不含对比语义。
 *
 * 本期仅提供同源 SQL 下推实现（JdbcPushDownCompareEngine），
 * 后续异构数据源对比可通过新增引擎实现扩展，SPI 与 Context 结构零改动。
 */
public interface CompareExecutionEngine {

    /**
     * 当前引擎是否支持执行该对比上下文（能力匹配，如是否同源）
     */
    boolean supports(CompareEngineContext context);

    /**
     * 执行对比，返回结构化结果（diff 指标已在引擎内计算完成）
     */
    CompareResult execute(CompareEngineContext context) throws Exception;

    /**
     * 取消执行（对照 DataVines EngineExecutor.cancel）。
     *
     * 默认空实现：本期同源下推引擎通过 {@link CompareEngineContext#isCancelled()}
     * 在各 SQL 执行检查点轮询取消标志实现协同终止；
     * 后续持有 Statement/进程句柄的引擎可覆写本方法做主动中断（如 statement.cancel()）。
     */
    default void cancel() {
    }
}
