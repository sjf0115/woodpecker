package com.data.woodpecker.entity;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 数据对比任务
 */
@Data
public class DataCompareTask {
    private Long id;
    private Long workspaceId;
    private String name;
    /** 对比模式: TABLE-表模式 / SQL-SQL模式 */
    private String mode;
    /** 对比配置JSON(source/target/setting，即脚本模式内容) */
    private String configJson;
    /** CREATED/RUNNING/SUCCESS/FAILED */
    private String status;
    private String creator;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
