package com.data.woodpecker.runner.core;

import ch.qos.logback.classic.LoggerContext;
import ch.qos.logback.classic.sift.SiftingAppender;
import com.data.woodpecker.entity.DataCompareExecution;
import com.data.woodpecker.entity.DataCompareTask;
import com.data.woodpecker.mapper.DataCompareExecutionMapper;
import com.data.woodpecker.mapper.DataCompareTaskMapper;
import com.data.woodpecker.service.CompareEngine;
import com.google.gson.Gson;
import com.woodpecker.common.CommonConstants;
import com.woodpecker.common.log.JobExecutionLogDiscriminator;
import com.woodpecker.common.utils.CommonPropertyUtils;
import com.woodpecker.common.utils.DateUtils;
import com.woodpecker.common.utils.LoggerUtils;
import com.woodpecker.common.utils.NetUtils;
import com.woodpecker.common.utils.Stopper;
import com.woodpecker.common.utils.ThreadUtils;
import com.woodpecker.engine.api.entity.CompareScriptConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 执行管理器（对照 DataVines JobExecuteManager，控制流逐段保留）。
 *
 * 三类线程 + 两个队列：
 * - TaskExecutionExecutor：消费 jobExecutionQueue，EXECUTE → ack 落库/入缓存/提交线程池/挂超时；KILL → doKillCommand
 * - TaskExecutionResponseOperator：消费 responseQueue，串行落库终态（SUCCESS 移除；FAILED 重试递减重入队，
 *   重试用尽调 CompareEngine.finishAsFailed；KILL 回写 KILL + 任务状态）
 * - 超时定时：ScheduledExecutorService 替代 DataVines 的 netty HashedWheelTimer（woodpecker 无 netty 依赖），
 *   到点查 unFinishedMap，仍在执行则 doKillCommand，已完结则跳过（保留 dv 语义）
 */
@Component
public class TaskExecutionManager {

    private final Logger logger = LoggerFactory.getLogger(TaskExecutionManager.class);

    /** 执行命令队列（EXECUTE/KILL） */
    private final LinkedBlockingQueue<CommandContext> taskExecutionQueue = new LinkedBlockingQueue<>();

    /** 本节点未完结执行（executionId → request），超时检查与 response 处理依据 */
    private final ConcurrentHashMap<Long, TaskExecutionRequest> unFinishedTaskExecutionMap = new ConcurrentHashMap<>();

    /** 回报队列（ACK/RESPONSE），串行落库保证状态顺序 */
    private final LinkedBlockingQueue<TaskExecutionResponseContext> responseQueue = new LinkedBlockingQueue<>();

    /** 超时定时器（executionId → future，完结时取消） */
    private final ConcurrentHashMap<Long, ScheduledFuture<?>> timeoutFutures = new ConcurrentHashMap<>();

    private final ExecutorService executorService;

    private final ExecutorService taskExecuteService;

    private final ScheduledExecutorService timeoutTimer;

    private final TaskExecutionCache taskExecutionCache = TaskExecutionCache.getInstance();

    private final DataCompareExecutionMapper executionMapper;

    private final DataCompareTaskMapper taskMapper;

    private final CompareEngine compareEngine;

    private final Gson gson = new Gson();

    public TaskExecutionManager(DataCompareExecutionMapper executionMapper,
                                DataCompareTaskMapper taskMapper,
                                CompareEngine compareEngine) {
        this.executionMapper = executionMapper;
        this.taskMapper = taskMapper;
        this.compareEngine = compareEngine;
        this.executorService = Executors.newFixedThreadPool(5, new NamedThreadFactory("task-executor-"));
        this.taskExecuteService = Executors.newFixedThreadPool(
                CommonPropertyUtils.getInt(CommonPropertyUtils.EXEC_THREADS, CommonPropertyUtils.EXEC_THREADS_DEFAULT),
                new NamedThreadFactory("task-execute-"));
        this.timeoutTimer = ThreadUtils.newDaemonThreadScheduledExecutor("Task-Execute-Timeout", 1);
    }

    public void start() {
        executorService.submit(new TaskExecutionExecutor());
        logger.info("task executor start");

        executorService.submit(new TaskExecutionResponseOperator());
        logger.info("task execution response operator start");
    }

    // ==================== 命令入口（TaskSchedulerThread 调用） ====================

    /**
     * 认领 START 命令：构建执行请求 → 放入未完结 Map → 投递执行队列（对照 addExecuteCommand）
     */
    public void addExecuteCommand(DataCompareExecution execution) {
        TaskExecutionRequest request = buildTaskExecutionRequest(execution);

        logger.info("put into wait queue to send, execution {}", request.getExecutionId());
        unFinishedTaskExecutionMap.put(request.getExecutionId(), request);
        CommandContext commandContext = new CommandContext();
        commandContext.setCommandCode(CommandCode.TASK_EXECUTE_REQUEST);
        commandContext.setExecutionId(request.getExecutionId());
        commandContext.setRequest(request);
        taskExecutionQueue.offer(commandContext);
    }

    /**
     * 认领 KILL 命令（对照 addKillCommand）
     */
    public void addKillCommand(Long executionId) {
        CommandContext commandContext = new CommandContext();
        commandContext.setCommandCode(CommandCode.TASK_KILL_REQUEST);
        commandContext.setExecutionId(executionId);
        taskExecutionQueue.offer(commandContext);
    }

    /**
     * 构建执行请求（对照 buildJobExecutionRequest，dqc 参数体系替换为 task.configJson 直接解析）
     */
    private TaskExecutionRequest buildTaskExecutionRequest(DataCompareExecution execution) {
        DataCompareTask task = taskMapper.findById(execution.getTaskId());
        if (task == null) {
            throw new IllegalStateException("对比任务不存在: " + execution.getTaskId());
        }
        CompareScriptConfig config = gson.fromJson(task.getConfigJson(), CompareScriptConfig.class);
        if (config == null) {
            throw new IllegalStateException("对比任务配置解析失败: " + task.getId());
        }

        TaskExecutionRequest request = new TaskExecutionRequest();
        request.setExecutionId(execution.getId());
        request.setTaskId(task.getId());
        // 全小写 uniqueId，与日志 discriminator 落盘文件名一致（规避 dv 大小写不一致问题）
        request.setUniqueId("local_compare_" + execution.getId());
        request.setStatus(execution.getStatus());
        request.setExecuteHost(NetUtils.getAddr(CommonPropertyUtils.getInt(
                CommonPropertyUtils.SERVER_PORT, CommonPropertyUtils.SERVER_PORT_DEFAULT)));
        request.setRetryTimes(execution.getRetryTimes() == null ? 0 : execution.getRetryTimes());
        request.setTimeout(execution.getTimeout() == null || execution.getTimeout() <= 0
                ? 3600 : execution.getTimeout());
        request.setTask(task);
        request.setExecution(execution);
        request.setConfig(config);
        return request;
    }

    // ==================== 执行分派 ====================

    class TaskExecutionExecutor implements Runnable {

        @Override
        public void run() {
            while (Stopper.isRunning()) {
                try {
                    CommandContext commandContext = taskExecutionQueue.take();
                    Long executionId = commandContext.getExecutionId();
                    TaskExecutionRequest request = commandContext.getRequest();
                    if (unFinishedTaskExecutionMap.get(executionId) == null) {
                        continue;
                    }
                    switch (commandContext.getCommandCode()) {
                        case TASK_EXECUTE_REQUEST:
                            executeTaskExecution(request);
                            scheduleTimeout(request);
                            break;
                        case TASK_KILL_REQUEST:
                            doKillCommand(executionId);
                            break;
                        default:
                            break;
                    }
                } catch (Exception e) {
                    logger.error("dispatcher task error", e);
                    ThreadUtils.sleep(2000);
                }
            }
        }
    }

    /**
     * 启动执行：ack 落库（RUNNING/日志路径/执行节点）→ 入缓存 → 提交执行线程池（对照 executeJobExecution）
     */
    private void executeTaskExecution(TaskExecutionRequest request) {
        request.setStartTime(LocalDateTime.now());
        request.setLogPath(getExecutionLogPath(request));
        doAck(request);

        TaskExecutionRunner runner = new TaskExecutionRunner(request, compareEngine, this);
        TaskExecutionContext context = new TaskExecutionContext();
        context.setRequest(request);
        context.setRunner(runner);
        taskExecutionCache.cache(context);

        logger.info("submit task execution {} into threadpool", request.getUniqueId());
        taskExecuteService.submit(runner);
    }

    /**
     * 超时定时（对照 JobExecutionTimeoutTimerTask，HashedWheelTimer → ScheduledExecutorService）：
     * timeout+2s 到点仍未完结则 kill
     */
    private void scheduleTimeout(TaskExecutionRequest request) {
        Long executionId = request.getExecutionId();
        ScheduledFuture<?> future = timeoutTimer.schedule(() -> {
            try {
                timeoutFutures.remove(executionId);
                TaskExecutionRequest executing = unFinishedTaskExecutionMap.get(executionId);
                if (executing == null) {
                    logger.info("task execution {} is finished, do nothing...", executionId);
                    return;
                }
                logger.info("task execution {} is timeout, will kill task execution", executionId);
                doKillCommand(executionId);
            } catch (Exception e) {
                logger.error("timeout check error, execution {}", executionId, e);
            }
        }, request.getTimeout() + 2L, TimeUnit.SECONDS);
        timeoutFutures.put(executionId, future);
    }

    private void doAck(TaskExecutionRequest request) {
        request.setStatus(ExecutionStatus.RUNNING.name());
        TaskExecutionResponseContext ackContext =
                new TaskExecutionResponseContext(CommandCode.TASK_EXECUTE_ACK, request);
        putResponse(ackContext);
    }

    /**
     * 执行日志文件路径（对照 getJobExecutionLogPath，从 SiftingAppender discriminator 取 logBase，
     * logback 未装配 JOB_LOG_FILE 时回退默认 logs 目录）
     */
    private String getExecutionLogPath(TaskExecutionRequest request) {
        String baseLog = resolveLogBase();
        String relativePath = baseLog
                + CommonConstants.SINGLE_SLASH + LoggerUtils.JOB_LOGGER_INFO_PREFIX.toLowerCase()
                + CommonConstants.SINGLE_SLASH + DateUtils.format(LocalDateTime.now(), DateUtils.YYYYMMDD)
                + CommonConstants.SINGLE_SLASH + request.getUniqueId() + ".log";
        if (baseLog.startsWith(CommonConstants.SINGLE_SLASH)) {
            return relativePath;
        }
        return System.getProperty("user.dir") + CommonConstants.SINGLE_SLASH + relativePath;
    }

    private String resolveLogBase() {
        try {
            return ((JobExecutionLogDiscriminator) ((SiftingAppender) ((LoggerContext) LoggerFactory
                    .getILoggerFactory()).getLogger("ROOT").getAppender("JOB_LOG_FILE"))
                    .getDiscriminator()).getLogBase();
        } catch (Exception e) {
            logger.warn("resolve JOB_LOG_FILE logBase failed, fallback to 'logs'", e);
            return "logs";
        }
    }

    /**
     * 终止执行（对照 doKillCommand）：缓存有 Runner → runner.kill()（终态由 Runner 回报）；
     * 未起跑 → 直接回写 KILL 落库
     */
    private void doKillCommand(Long executionId) {
        TaskExecutionContext context = taskExecutionCache.getById(executionId);

        if (context != null) {
            TaskExecutionRunner runner = context.getRunner();
            runner.kill();
        } else {
            if (unFinishedTaskExecutionMap.get(executionId) == null) {
                return;
            }

            unFinishedTaskExecutionMap.remove(executionId);
            DataCompareExecution execution = executionMapper.findById(executionId);
            if (execution != null && !ExecutionStatus.of(execution.getStatus()).typeIsFinished()) {
                executionMapper.updateStatus(executionId, ExecutionStatus.KILL.name(), LocalDateTime.now());
                taskMapper.updateStatus(execution.getTaskId(), ExecutionStatus.KILL.name());
            }
        }
    }

    // ==================== 回报处理 ====================

    /**
     * Runner 结束回报入口（对照 JobExecutionResponseProcessor.processJobExecutionExecuteResponse）
     */
    public void processTaskExecutionResponse(TaskExecutionResponseContext responseContext) {
        putResponse(responseContext);
    }

    private void putResponse(TaskExecutionResponseContext responseContext) {
        responseQueue.offer(responseContext);
    }

    class TaskExecutionResponseOperator implements Runnable {

        @Override
        public void run() {
            while (Stopper.isRunning()) {
                try {
                    TaskExecutionResponseContext response = responseQueue.take();
                    TaskExecutionRequest request = response.getRequest();
                    Long executionId = request.getExecutionId();
                    DataCompareExecution execution = executionMapper.findById(executionId);
                    if (execution == null) {
                        logger.warn("task execution id not exist: {}", executionId);
                        unFinishedTaskExecutionMap.remove(executionId);
                        taskExecutionCache.remove(executionId);
                        continue;
                    }

                    switch (response.getCommandCode()) {
                        case TASK_EXECUTE_ACK:
                            logger.info("task execution ack response: {}", executionId);
                            executionMapper.updateAck(executionId, request.getStatus(),
                                    request.getStartTime(), request.getLogPath(), request.getExecuteHost());
                            taskMapper.updateStatus(request.getTaskId(), ExecutionStatus.RUNNING.name());
                            break;
                        case TASK_EXECUTE_RESPONSE:
                            handleExecuteResponse(request, execution);
                            break;
                        default:
                            break;
                    }
                } catch (Exception e) {
                    logger.error("operate task response error", e);
                }
            }
        }
    }

    /**
     * 终态回报处理（对照 JobExecutionResponseOperator 的 JOB_EXECUTE_RESPONSE 分支）：
     * SUCCESS → 移除缓存（结果已由 CompareEngine 落库）；
     * FAILED → 重试次数未用尽则递减重入队，用尽则 finishAsFailed 落库 + 失败通知；
     * KILL → 回写 KILL + 任务状态
     */
    private void handleExecuteResponse(TaskExecutionRequest request, DataCompareExecution execution) {
        Long executionId = request.getExecutionId();
        unFinishedTaskExecutionMap.put(executionId, request);
        ExecutionStatus status = ExecutionStatus.of(request.getStatus());
        if (status.typeIsSuccess()) {
            logger.info("task execution success response: {}", executionId);
            removeFinished(executionId);
        } else if (status.typeIsFailure()) {
            logger.info("task execution failure response: {}, errorMsg: {}", executionId, request.getErrorMsg());
            int retryNum = request.getRetryTimes();
            if (retryNum > 0) {
                logger.info("retry task execution: {}, remaining retryTimes: {}", executionId, retryNum - 1);
                request.setRetryTimes(retryNum - 1);
                executionMapper.updateRetryTimes(executionId, retryNum - 1);

                CommandContext commandContext = new CommandContext();
                commandContext.setCommandCode(CommandCode.TASK_EXECUTE_REQUEST);
                commandContext.setExecutionId(executionId);
                commandContext.setRequest(request);
                taskExecutionQueue.offer(commandContext);
            } else {
                // 重试用尽：FAILED 落库 + 失败通知（对照 sendErrorEmail + updateJobExecutionAndRemoveCache）
                compareEngine.finishAsFailed(request, request.getErrorMsg());
                removeFinished(executionId);
            }
        } else if (status.typeIsCancel()) {
            logger.info("task execution cancel response: {}", executionId);
            executionMapper.updateStatus(executionId, ExecutionStatus.KILL.name(), LocalDateTime.now());
            taskMapper.updateStatus(execution.getTaskId(), ExecutionStatus.KILL.name());
            removeFinished(executionId);
        } else if (status.typeIsRunning()) {
            logger.info("task execution running response: {}", executionId);
        }
    }

    private void removeFinished(Long executionId) {
        unFinishedTaskExecutionMap.remove(executionId);
        taskExecutionCache.remove(executionId);
        ScheduledFuture<?> future = timeoutFutures.remove(executionId);
        if (future != null) {
            future.cancel(false);
        }
    }

    // ==================== 生命周期 ====================

    public void close() {
        if (executorService != null) {
            executorService.shutdown();
        }
        if (taskExecuteService != null) {
            taskExecuteService.shutdown();
        }
        if (timeoutTimer != null) {
            timeoutTimer.shutdown();
        }
    }

    /** 命名线程工厂（对照 DataVines NamedThreadFactory） */
    private static class NamedThreadFactory implements java.util.concurrent.ThreadFactory {

        private final String prefix;

        private final AtomicInteger index = new AtomicInteger(0);

        NamedThreadFactory(String prefix) {
            this.prefix = prefix;
        }

        @Override
        public Thread newThread(Runnable r) {
            return new Thread(r, prefix + index.incrementAndGet());
        }
    }
}
