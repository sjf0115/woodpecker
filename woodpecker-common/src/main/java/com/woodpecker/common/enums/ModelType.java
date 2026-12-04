package com.woodpecker.common.enums;

/**
 * 功能：业务模型类型（用于生成带前缀的业务ID）
 * 移植自 profile-platform，仅保留 woodpecker 相关类型
 */
public enum ModelType {
    // 数据源
    DATASOURCE("05", "数据源"),
    // 数据对比
    COMPARE("06", "数据对比"),
    // 探索任务
    EXPLORER("07", "探索任务"),
    ;

    private String code;
    private String message;

    ModelType(String code, String message) {
        this.code = code;
        this.message = message;
    }

    public String getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
