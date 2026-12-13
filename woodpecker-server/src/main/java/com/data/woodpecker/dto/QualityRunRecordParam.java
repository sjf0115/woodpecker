package com.data.woodpecker.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 质量运行记录 列表查询参数。
 */
@Data
public class QualityRunRecordParam implements Serializable {

    private static final long serialVersionUID = -1L;

    private String ruleName;
    private String dimension;
    private String checkStatus;
    private String handleStatus;
    private String level;
}
