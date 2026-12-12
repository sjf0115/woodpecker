package com.woodpecker.common.log;

import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import com.woodpecker.common.utils.LoggerUtils;

/**
 * 执行日志过滤器：仅接受运行在「对比执行线程」上的日志事件，其余一律拒绝。
 *
 * 迁移自 DataVines JobExecutionLogFilter，判定依据由「线程名前缀 JobExecutionLogInfo」
 * 改为「线程名前缀 [JobExecutionUniqueId=」，原因：
 * woodpecker 的 TaskExecutionRunner 在执行期间将线程名置为 buildJobExecutionLoggerName 结果
 * （形如 {@code [JobExecutionUniqueId=JOB-20220320-local_compare_15}），
 * 该线程上所有日志（含引擎内部类 logger）线程名均携带此标记，可被完整分片到同一执行日志文件。
 *
 * 同时移除对未配置的 level 字段的引用，规避原版 {@code getLevel().isGreaterOrEqual(null)} 的 NPE。
 */
public class JobExecutionLogFilter extends Filter<ILoggingEvent> {

    @Override
    public FilterReply decide(ILoggingEvent event) {
        String threadName = event.getThreadName();
        if (threadName != null && threadName.startsWith(LoggerUtils.JOB_UNIQUE_ID_LOG_FORMAT)) {
            return FilterReply.ACCEPT;
        }
        return FilterReply.DENY;
    }
}
