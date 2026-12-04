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
    /** PENDING/RUNNING/SUCCESS/FAILED */
    private String status;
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
