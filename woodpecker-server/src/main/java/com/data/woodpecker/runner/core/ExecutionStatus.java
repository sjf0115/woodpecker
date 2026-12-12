package com.data.woodpecker.runner.core;

/**
 * 执行状态机（对照 DataVines io.datavines.common.enums.ExecutionStatus，裁剪为字符串状态）。
 *
 * 相比 woodpecker 原有 PENDING/RUNNING/SUCCESS/FAILED，新增 KILL（强制终止），
 * 与执行框架的 kill 能力对齐；状态以字符串落库到 data_compare_execution.status。
 */
public enum ExecutionStatus {

    /** 待执行（已提交，等待调度线程认领） */
    PENDING,

    /** 执行中 */
    RUNNING,

    /** 执行成功 */
    SUCCESS,

    /** 执行失败 */
    FAILED,

    /** 强制终止 */
    KILL;

    public boolean typeIsSuccess() {
        return this == SUCCESS;
    }

    public boolean typeIsFailure() {
        return this == FAILED;
    }

    public boolean typeIsCancel() {
        return this == KILL;
    }

    public boolean typeIsRunning() {
        return this == RUNNING;
    }

    /** 是否为终态（不再变更） */
    public boolean typeIsFinished() {
        return this == SUCCESS || this == FAILED || this == KILL;
    }

    public static ExecutionStatus of(String status) {
        if (status == null) {
            return PENDING;
        }
        for (ExecutionStatus value : values()) {
            if (value.name().equalsIgnoreCase(status)) {
                return value;
            }
        }
        throw new IllegalArgumentException("invalid execution status : " + status);
    }
}
