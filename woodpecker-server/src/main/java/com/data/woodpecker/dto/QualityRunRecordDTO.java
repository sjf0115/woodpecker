package com.data.woodpecker.dto;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 质量运行记录 DTO（tags 为字符串数组）。
 */
@Data
public class QualityRunRecordDTO implements Serializable {

    private static final long serialVersionUID = -1L;

    private Long id;
    private Long monitorId;
    private Long ruleId;
    private String ruleName;
    private String dimension;
    private List<String> tags;
    private String checkStatus;
    private String problemHandle;
    private String handleStatus;
    private String level;
    private Date gmtCreate;
}
