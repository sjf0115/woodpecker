package com.data.woodpecker.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ExplorerTask {
    private Long id;
    private Long workspaceId;
    private String taskName;
    private String dataSourceId;
    private String databaseName;
    private String tableName;
    private Boolean fieldExplorer;
    private Integer sampleRate;
    private Integer parallelism;
    private String status;
    private String message;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
