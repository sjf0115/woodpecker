package com.data.woodpecker.dto;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 质量监控任务 创建/编辑请求。
 */
@Data
public class QualityMonitorRequest implements Serializable {

    private static final long serialVersionUID = -1L;

    private Long id;
    private String name;
    private String description;
    /** 目标表名 */
    private String table;
    private List<String> tags;
    /** 触发方式 */
    private String trigger;
    private Integer status;
}
