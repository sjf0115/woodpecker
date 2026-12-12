package com.data.woodpecker.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 对比任务定时调度（对应表 data_compare_schedule，迁移自 DataVines dv_job_schedule）。
 *
 * status=1(启用) 时由 Quartz 按 cronExpression 周期触发 executeTask(SCHEDULE)，
 * status=0(停用) 时从 Quartz 摘除。一个对比任务至多一条调度。
 */
@Data
public class DataCompareSchedule {

    private Long id;

    private Long workspaceId;

    /** 对比任务 ID */
    private Long taskId;

    /** cron 表达式 */
    private String cronExpression;

    /** 状态: 0-停用 / 1-启用 */
    private Integer status;

    /** 生效开始时间（null 表示立即生效） */
    private LocalDateTime startTime;

    /** 生效结束时间（null 表示不限） */
    private LocalDateTime endTime;

    private String creator;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    // ===== 非持久化字段：列表联表展示任务名 =====

    /** 对比任务名称（join data_compare_task 填充，不落库） */
    private transient String taskName;

    /** 对比模式（join data_compare_task 填充，不落库） */
    private transient String taskMode;

    /** 下次触发时间（启用时由 Quartz 计算填充，不落库） */
    private transient String nextFireTime;
}
