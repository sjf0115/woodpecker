package com.data.woodpecker.dto;

import com.woodpecker.engine.api.entity.CompareScriptConfig;
import lombok.Data;

/**
 * 新建数据对比请求
 */
@Data
public class CompareTaskCreateRequest {

    /** 对比任务名称 */
    private String name;

    /** 对比模式: TABLE-表模式 / SQL-SQL模式 */
    private String mode;

    /** 创建人 */
    private String creator;

    /** 对比配置 */
    private CompareScriptConfig config;
}
