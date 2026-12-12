package com.data.woodpecker.runner.core;

import lombok.Data;

/**
 * 执行队列元素（对照 DataVines io.datavines.server.dqc.coordinator.cache.CommandContext）。
 *
 * 调度线程将 START/KILL 命令封装为 CommandContext 投递到 TaskExecutionManager 的执行队列，
 * 由管理器的消费线程按 commandCode 分派执行或终止。
 */
@Data
public class CommandContext {

    /** 命令码 */
    private CommandCode commandCode;

    /** 执行记录 ID */
    private Long executionId;

    /** 执行请求（EXECUTE 命令携带；KILL 命令仅需 executionId） */
    private TaskExecutionRequest request;
}
