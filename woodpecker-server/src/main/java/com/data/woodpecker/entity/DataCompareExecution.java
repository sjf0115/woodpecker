package com.data.woodpecker.entity;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 数据对比执行记录
 */
@Data
public class DataCompareExecution {
    private Long id;
    private Long taskId;
    /** PENDING/RUNNING/SUCCESS/FAILED/KILL */
    private String status;
    /** 触发方式: MANUAL-手动 / SCHEDULE-定时 */
    private String triggerType;
    /** 调度时间(定时触发的计划时间) */
    private java.time.LocalDateTime scheduleTime;
    /** 执行日志文件路径 */
    private String logPath;
    /** 执行节点(host:port) */
    private String executeHost;
    /** 剩余重试次数 */
    private Integer retryTimes;
    /** 超时时间(秒) */
    private Integer timeout;
    private String errorMsg;
    /** 总体概况JSON */
    private String summaryJson;
    /** Diff明细JSON(最多1000行) */
    private String detailJson;
    /** 实际执行的对比SQL */
    private String compareSql;
    private LocalDateTime startedAt;
    private LocalDateTime finishedAt;
    private LocalDateTime createdAt;
}
