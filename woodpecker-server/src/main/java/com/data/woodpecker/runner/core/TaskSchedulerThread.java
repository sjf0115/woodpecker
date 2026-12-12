package com.data.woodpecker.runner.core;

import com.data.woodpecker.entity.DataCompareExecution;
import com.data.woodpecker.mapper.DataCompareExecutionMapper;
import com.data.woodpecker.runner.command.Command;
import com.data.woodpecker.runner.command.CommandMapper;
import com.data.woodpecker.runner.command.CommandType;
import com.woodpecker.common.CommonConstants;
import com.woodpecker.common.utils.CommonPropertyUtils;
import com.woodpecker.common.utils.NetUtils;
import com.woodpecker.common.utils.Stopper;
import com.woodpecker.common.utils.ThreadUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/**
 * 调度线程（对照 DataVines JobScheduler.run 逐段保留，去 registry 分片实参）。
 *
 * 轮询循环：
 * 1. 拉取投递到本节点的 KILL 命令 → manager.addKillCommand → 删命令
 * 2. 按槽位 MOD(id,totalSlot)=slot 拉取一条 START 命令 → 加载 execution →
 *    manager.addExecuteCommand → 删命令
 * 3. 异常退避（RETRY_BACKOFF），坏命令置 ERROR 避免反复重试
 *
 * 注：DataVines 的 OSUtils.checkResource 资源门限在 woodpecker 已整体注释，
 * 单节点本期省略该检查，多节点部署时随 registry 插件一并补回。
 */
public class TaskSchedulerThread extends Thread {

    private static final Logger logger = LoggerFactory.getLogger(TaskSchedulerThread.class);

    private static final int[] RETRY_BACKOFF = {1, 2, 3, 5, 10, 10, 10, 10, 10, 10, 10, 10, 10, 10};

    private final CommandMapper commandMapper;

    private final DataCompareExecutionMapper executionMapper;

    private final TaskExecutionManager taskExecutionManager;

    private final Register register;

    public TaskSchedulerThread(CommandMapper commandMapper,
                               DataCompareExecutionMapper executionMapper,
                               TaskExecutionManager taskExecutionManager,
                               Register register) {
        this.commandMapper = commandMapper;
        this.executionMapper = executionMapper;
        this.taskExecutionManager = taskExecutionManager;
        this.register = register;
        setName("Task-Scheduler-Thread");
    }

    @Override
    public void run() {
        logger.info("task scheduler started");

        int retryNum = 0;
        while (Stopper.isRunning()) {
            Command command = null;
            try {
                String executeHost = NetUtils.getAddr(CommonPropertyUtils.getInt(
                        CommonPropertyUtils.SERVER_PORT, CommonPropertyUtils.SERVER_PORT_DEFAULT));

                // 获取执行地址在本机的 Kill 命令
                List<Command> killCommands = commandMapper.listKillCommandByExecuteHost(executeHost);
                if (killCommands != null && !killCommands.isEmpty()) {
                    for (Command killCommand : killCommands) {
                        if (killCommand != null) {
                            taskExecutionManager.addKillCommand(killCommand.getExecutionId());
                            logger.info("kill task execution {} in {}",
                                    killCommand.getExecutionId(), executeHost);
                            commandMapper.deleteById(killCommand.getId());
                        }
                    }
                }

                command = commandMapper.getStartCommand(register.getTotalSlot(), register.getSlot());
                if (command != null) {
                    DataCompareExecution execution = executionMapper.findById(command.getExecutionId());
                    if (execution == null) {
                        logger.warn("task execution not found, command id: {}", command.getId());
                        commandMapper.deleteById(command.getId());
                        continue;
                    }
                    if (ExecutionStatus.of(execution.getStatus()).typeIsFinished()) {
                        logger.warn("task execution {} already finished ({}), skip command {}",
                                execution.getId(), execution.getStatus(), command.getId());
                        commandMapper.deleteById(command.getId());
                        continue;
                    }

                    logger.info("start submit task execution: {}", execution.getId());
                    taskExecutionManager.addExecuteCommand(execution);
                    logger.info("submit success, task execution: {}", execution.getId());
                    commandMapper.deleteById(command.getId());

                    ThreadUtils.sleep(CommonConstants.SLEEP_TIME_MILLIS);
                } else {
                    ThreadUtils.sleep(CommonConstants.SLEEP_TIME_MILLIS * 4);
                }

                retryNum = 0;
            } catch (Exception e) {
                retryNum++;
                if (command != null) {
                    commandMapper.updateType(command.getId(), CommandType.ERROR.name());
                }
                logger.error("schedule task error", e);
                ThreadUtils.sleep(CommonConstants.SLEEP_TIME_MILLIS * RETRY_BACKOFF[retryNum % RETRY_BACKOFF.length]);
            }
        }
        logger.info("task scheduler stopped");
    }
}
