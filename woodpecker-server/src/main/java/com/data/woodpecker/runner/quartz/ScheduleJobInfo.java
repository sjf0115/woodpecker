package com.data.woodpecker.runner.quartz;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 调度作业信息（对照 DataVines ScheduleJobInfo，裁剪掉 dqc/datasource/taskType 语义）。
 *
 * 承载 Quartz 注册所需的 cron 与生效时间窗，并携带对比任务 ID 供 CompareScheduleJob 触发执行。
 */
@Data
public class ScheduleJobInfo {

    /** 调度记录 ID（data_compare_schedule.id） */
    private Long id;

    /** 对比任务 ID（data_compare_task.id） */
    private Long taskId;

    /** cron 表达式 */
    private String cronExpression;

    /** 生效开始时间（null 表示立即生效） */
    private LocalDateTime startTime;

    /** 生效结束时间（null 表示不限） */
    private LocalDateTime endTime;

    public ScheduleJobInfo() {
    }

    public ScheduleJobInfo(Long id, Long taskId, String cronExpression,
                           LocalDateTime startTime, LocalDateTime endTime) {
        this.id = id;
        this.taskId = taskId;
        this.cronExpression = cronExpression;
        this.startTime = startTime;
        this.endTime = endTime;
    }
}
