package com.data.woodpecker.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 质量监控任务 列表查询参数。
 */
@Data
public class QualityMonitorParam implements Serializable {

    private static final long serialVersionUID = -1L;

    private String table;
    private String keyword;
    private Integer status;
}
