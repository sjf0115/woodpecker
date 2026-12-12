package com.data.woodpecker.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 定时对比调度新建/编辑请求。
 */
@Data
public class CompareScheduleRequest {

    /** 调度记录 ID（编辑时传，新建忽略） */
    private Long id;

    /** 对比任务 ID */
    private Long taskId;

    /** cron 表达式 */
    private String cronExpression;

    /** 状态: 0-停用 / 1-启用（新建默认 0） */
    private Integer status;

    /** 生效开始时间（null 表示立即生效） */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime startTime;

    /** 生效结束时间（null 表示不限） */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime endTime;
}
