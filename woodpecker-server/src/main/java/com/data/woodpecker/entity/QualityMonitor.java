package com.data.woodpecker.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

/**
 * 质量监控任务（DO，对应表 quality_monitor）。
 * 属性对齐前端：table(col table_name)/trigger(col trigger_type)/tags(JSON)。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QualityMonitor implements Serializable {

    private static final long serialVersionUID = -1L;

    private Long id;
    private Long workspaceId;
    /** 监控名称 */
    private String name;
    /** 监控描述 */
    private String description;
    /** 目标表名 */
    private String table;
    /** 标签 JSON 数组字符串 */
    private String tags;
    /** 触发方式: 调度触发/定时触发/数据变更触发/手动触发 */
    private String trigger;
    /** 状态: 1-启用, 2-停用 */
    private Integer status;
    private String creator;
    private String modifier;
    private Date gmtCreate;
    private Date gmtModified;
}
