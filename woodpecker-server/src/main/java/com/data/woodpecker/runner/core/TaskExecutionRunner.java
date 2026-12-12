package com.data.woodpecker.runner.core;

import com.data.woodpecker.service.CompareEngine;
import com.woodpecker.common.utils.LoggerUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * 单次对比执行器（对照 DataVines JobRunner，逐行保留主体骨架）。
 *
 * 执行流程：构建独立 taskLogger（logger 名携带 uniqueId，由 logback SiftingAppender
 * 分片落盘）→ 设置线程名 → 调 CompareEngine.executeSync 同步执行 → finally 回报终态。
 *
 * kill 语义：置 cancelled 标志 + 中断执行线程；引擎在 SQL 执行检查点感知取消，
 * 被中断/取消后以 KILL 状态回报（对照 JobRunner.kill + engineExecutor.cancel）。
 */
public class TaskExecutionRunner implements Runnable {

    private final Logger logger = LoggerFactory.getLogger(TaskExecutionRunner.class);

    private final TaskExecutionRequest request;

    private final CompareEngine compareEngine;

    private final TaskExecutionManager manager;

    /** 取消标志：kill() 置位，引擎检查点/异常路径读取 */
    private final AtomicBoolean cancelled = new AtomicBoolean(false);

    private volatile Thread currentThread;

    public TaskExecutionRunner(TaskExecutionRequest request, CompareEngine compareEngine,
                               TaskExecutionManager manager) {
        this.request = request;
        this.compareEngine = compareEngine;
        this.manager = manager;
    }

    @Override
    public void run() {
        currentThread = Thread.currentThread();
        TaskExecutionResponseContext response = new TaskExecutionResponseContext();
        response.setCommandCode(CommandCode.TASK_EXECUTE_RESPONSE);
        response.setRequest(request);
        try {
            logger.info("start to run task execution [{}]", request.getExecutionId());
            String taskLoggerName = LoggerUtils.buildJobExecutionLoggerName(
                    LoggerUtils.JOB_LOGGER_INFO_PREFIX, request.getUniqueId());

            // custom logger：logger 名携带 uniqueId，SiftingAppender 按 discriminator 分片落盘
            Logger taskLogger = LoggerFactory.getLogger(taskLoggerName);
            Thread.currentThread().setName(taskLoggerName);

            compareEngine.executeSync(request, cancelled, taskLogger);

            request.setStatus(ExecutionStatus.SUCCESS.name());
        } catch (Exception e) {
            logger.error("task execution {} failure", request.getExecutionId(), e);
            if (cancelled.get() || Thread.currentThread().isInterrupted()) {
                request.setStatus(ExecutionStatus.KILL.name());
            } else {
                request.setStatus(ExecutionStatus.FAILED.name());
            }
            request.setErrorMsg(e.getMessage());
        } finally {
            request.setEndTime(LocalDateTime.now());
            manager.processTaskExecutionResponse(response);
        }
    }

    /**
     * 终止执行（对照 JobRunner.kill）：置取消标志 → 主动中断底层 JDBC 查询 → 中断执行线程。
     *
     * JDBC 阻塞读不响应线程 interrupt，故必须由 {@link CompareEngine#cancelExecution} 查在执上下文
     * 对当前 Statement 调用 {@code statement.cancel()} 才能尽早终止长查询；
     * 引擎同时在每条 SQL 检查点感知 cancelFlag，被中断/取消后以 KILL 状态回报。
     */
    public void kill() {
        cancelled.set(true);
        try {
            compareEngine.cancelExecution(request.getExecutionId());
        } catch (Exception e) {
            logger.warn("cancel execution {} engine query failed", request.getExecutionId(), e);
        }
        Thread thread = currentThread;
        if (thread != null) {
            thread.interrupt();
        }
    }

    /** 引擎检查点调用：是否已被取消 */
    public boolean isCancelled() {
        return cancelled.get();
    }
}
