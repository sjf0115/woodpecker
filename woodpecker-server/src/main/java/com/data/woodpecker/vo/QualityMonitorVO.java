package com.data.woodpecker.vo;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 质量监控任务 VO（对齐前端 QualityMonitor）。
 */
@Data
public class QualityMonitorVO implements Serializable {

    private static final long serialVersionUID = -1L;

    private Long id;
    private String name;
    private String description;
    private String table;
    private List<String> tags;
    private String trigger;
}
