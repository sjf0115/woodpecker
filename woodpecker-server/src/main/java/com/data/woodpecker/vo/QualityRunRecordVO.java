package com.data.woodpecker.vo;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 质量运行记录 VO（对齐前端 RunRecord）。
 */
@Data
public class QualityRunRecordVO implements Serializable {

    private static final long serialVersionUID = -1L;

    private Long id;
    private String ruleName;
    private String dimension;
    private List<String> tags;
    private String checkStatus;
    private String problemHandle;
    private String handleStatus;
    private String level;
}
