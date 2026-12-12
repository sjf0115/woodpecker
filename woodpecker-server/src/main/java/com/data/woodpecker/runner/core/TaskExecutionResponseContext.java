package com.data.woodpecker.runner.core;

import lombok.Data;

/**
 * 执行回报队列元素（对照 DataVines JobExecutionResponseContext + JobExecuteAckCommand/JobExecuteResponseCommand）。
 *
 * DataVines 用 ack/response 两类命令跨节点回报；woodpecker 单机进程内合并为一个回报上下文：
 * - TASK_EXECUTE_ACK：Runner 起跑前回报（回写 RUNNING/日志路径/执行节点/开始时间）
 * - TASK_EXECUTE_RESPONSE：Runner 结束回报（回写终态 SUCCESS/FAILED/KILL）
 * 由 TaskExecutionManager 的回报处理线程串行消费，保证状态落库顺序。
 */
@Data
public class TaskExecutionResponseContext {

    /** 命令码：TASK_EXECUTE_ACK / TASK_EXECUTE_RESPONSE */
    private CommandCode commandCode;

    /** 执行请求（携带最新状态与时间） */
    private TaskExecutionRequest request;

    public TaskExecutionResponseContext() {
    }

    public TaskExecutionResponseContext(CommandCode commandCode, TaskExecutionRequest request) {
        this.commandCode = commandCode;
        this.request = request;
    }
}
