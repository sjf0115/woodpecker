package com.data.woodpecker.runner.core;

import lombok.Data;

/**
 * 执行上下文缓存元素（对照 DataVines JobExecutionContext）。
 *
 * 持有执行请求与 Runner，TaskExecutionManager 通过 {@link TaskExecutionCache}
 * 按 executionId 反查正在执行的 Runner 实现 kill 定向投递。
 */
@Data
public class TaskExecutionContext {

    /** 执行请求 */
    private TaskExecutionRequest request;

    /** 执行器（kill 时调用其 kill()） */
    private TaskExecutionRunner runner;
}
