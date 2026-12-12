package com.data.woodpecker.runner.core;

import com.data.woodpecker.entity.DataCompareExecution;
import com.data.woodpecker.entity.DataCompareTask;
import com.woodpecker.engine.api.entity.CompareScriptConfig;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 一次对比执行的运行时请求上下文（对照 DataVines JobExecutionRequest，裁剪为对比场景所需字段）。
 *
 * 由 TaskExecutionManager 在认领命令时基于 execution + task + config 构建，
 * 贯穿 ack → Runner 执行 → response 全流程，承载执行节点/日志路径/超时/重试等运行时信息。
 */
@Data
public class TaskExecutionRequest {

    /** 执行记录 ID */
    private Long executionId;

    /** 对比任务 ID */
    private Long taskId;

    /** 执行唯一标识，形如 local_compare_{executionId}，用于日志文件分片 */
    private String uniqueId;

    /** 执行状态（{@link ExecutionStatus} 的 name） */
    private String status;

    /** 执行节点 host:port */
    private String executeHost;

    /** 执行日志文件绝对路径 */
    private String logPath;

    /** 剩余重试次数 */
    private int retryTimes;

    /** 超时时间（秒） */
    private int timeout;

    /** 开始时间 */
    private LocalDateTime startTime;

    /** 结束时间 */
    private LocalDateTime endTime;

    /** 失败信息（response 阶段回填） */
    private String errorMsg;

    // ===== 执行所需的业务上下文（构建时快照，避免 Runner 内重复查库） =====

    /** 对比任务 */
    private DataCompareTask task;

    /** 执行记录 */
    private DataCompareExecution execution;

    /** 解析后的对比配置 */
    private CompareScriptConfig config;
}
