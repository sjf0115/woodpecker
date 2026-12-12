package com.data.woodpecker.runner.command;

/**
 * 执行命令类型（迁移自 DataVines io.datavines.server.enums.CommandType，裁剪为字符串状态机）。
 *
 * Command 驱动执行框架的协调介质：
 * - START：提交执行（API/定时调度写入，调度线程按槽位拉取）
 * - KILL：终止执行（kill API 写入，按 execute_host 定向拉取）
 * - ERROR：调度异常标记（调度线程处理失败时回写，避免坏命令反复重试）
 */
public enum CommandType {

    /** 启动一次执行 */
    START,

    /** 终止执行 */
    KILL,

    /** 命令处理出错 */
    ERROR
}
