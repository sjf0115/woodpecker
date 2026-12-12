package com.data.woodpecker.runner.core;

/**
 * 框架内部命令码（对照 DataVines io.datavines.server.dqc.command.CommandCode，裁剪掉远程通信/日志查看命令）。
 *
 * 单机进程内队列流转使用：
 * - TASK_EXECUTE_REQUEST：调度线程 → 执行管理器，请求执行
 * - TASK_KILL_REQUEST：调度线程/超时定时 → 执行管理器，请求终止
 * - TASK_EXECUTE_ACK：执行管理器内部，认领执行（回写 RUNNING/日志路径/执行节点）
 * - TASK_EXECUTE_RESPONSE：Runner → 执行管理器，执行结束回报（终态）
 */
public enum CommandCode {

    /** 请求执行 */
    TASK_EXECUTE_REQUEST,

    /** 请求终止 */
    TASK_KILL_REQUEST,

    /** 执行认领 */
    TASK_EXECUTE_ACK,

    /** 执行结束回报 */
    TASK_EXECUTE_RESPONSE
}
