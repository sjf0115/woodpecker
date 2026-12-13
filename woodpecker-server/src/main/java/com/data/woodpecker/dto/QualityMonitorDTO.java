package com.data.woodpecker.dto;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 质量监控任务 DTO（tags 为字符串数组）。
 */
@Data
public class QualityMonitorDTO implements Serializable {

    private static final long serialVersionUID = -1L;

    private Long id;
    private String name;
    private String description;
    private String table;
    private List<String> tags;
    private String trigger;
    private Integer status;
    private String creator;
    private Date gmtCreate;
    private Date gmtModified;
}
