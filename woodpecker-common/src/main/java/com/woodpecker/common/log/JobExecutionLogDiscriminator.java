package com.woodpecker.common.log;

import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.sift.AbstractDiscriminator;
import com.woodpecker.common.utils.LoggerUtils;

/**
 * 执行日志分片器：按「对比执行线程名」计算 SiftingAppender 的分片键（相对日志路径）。
 *
 * 迁移自 DataVines JobExecutionLogDiscriminator，判定依据由 loggerName 改为 threadName，
 * 与 {@link JobExecutionLogFilter} 保持一致：执行线程上所有日志（含引擎内部类 logger）
 * 线程名均形如 {@code [JobExecutionUniqueId=JOB-20220320-local_compare_15}，
 * 取 "=" 之后的片段 → 命中 "JOB-" 前缀 → 转小写并将 "-" 替换为 "/"，
 * 得到分片键 {@code job/20220320/local_compare_15}，最终落盘
 * {@code ${logBase}/job/20220320/local_compare_15.log}（与 TaskExecutionManager.getExecutionLogPath 一致）。
 *
 * 对不含 "=" 的线程名做防御处理返回 unknown_job_execution，规避原版 split("=")[1] 的数组越界。
 */
public class JobExecutionLogDiscriminator extends AbstractDiscriminator<ILoggingEvent> {

    private String key;

    private String logBase;

    @Override
    public String getDiscriminatingValue(ILoggingEvent event) {
        String threadName = event.getThreadName();
        if (threadName == null || !threadName.contains("=")) {
            return "unknown_job_execution";
        }
        String uniqueId = threadName.split("=")[1];
        String prefix = LoggerUtils.JOB_LOGGER_INFO_PREFIX + "-";
        if (uniqueId.startsWith(prefix)) {
            return uniqueId
                    .toLowerCase()
                    .replace("-", "/");
        } else {
            return "unknown_job_execution";
        }
    }

    @Override
    public void start() {
        started = true;
    }

    @Override
    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public String getLogBase() {
        return logBase;
    }

    public void setLogBase(String logBase) {
        this.logBase = logBase;
    }
}

