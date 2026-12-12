package com.data.woodpecker.runner.command;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 执行命令（迁移自 DataVines io.datavines.server.repository.entity.Command，对应表 command）。
 *
 * 执行框架的协调介质：提交执行/终止执行均先落库为命令，
 * 由 TaskSchedulerThread 轮询拉取后交给 TaskExecutionManager，
 * 保证进程重启后待执行命令不丢失，并保留多节点按槽位分片抢占的语义。
 */
@Data
public class Command implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    /** 命令类型 {@link CommandType} */
    private String type;

    /** 命令参数 JSON（预留，如 engine） */
    private String parameter;

    /** 执行记录 ID（data_compare_execution.id） */
    private Long executionId;

    /** 执行节点(host:port)，KILL 命令定向投递依据 */
    private String executeHost;

    /** 优先级: HIGH/MEDIUM/LOW（预留） */
    private String priority;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
