package com.data.woodpecker.runner.core;

import com.data.woodpecker.mapper.DataCompareExecutionMapper;
import com.data.woodpecker.mapper.DataCompareTaskMapper;
import com.data.woodpecker.runner.command.CommandMapper;
import com.woodpecker.common.utils.CommonPropertyUtils;
import com.woodpecker.common.utils.Stopper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;

/**
 * 执行框架启动装配（对照 DataVines DataVinesServer 的 coordinator/executor 装配段）。
 *
 * DataVines 用 JobExternalService 聚合十几个 MyBatis-Plus service + SpringApplicationContext
 * 静态取 bean；woodpecker 改为构造注入 + 本装配类，职责：
 * - @PostConstruct：注入 server.port 到 CommonPropertyUtils（供 NetUtils 拼 execute_host）
 *   → 清理遗留 PENDING/RUNNING 执行与遗留 START 命令（单节点 failover 退化实现）
 *   → 启动 manager 的执行/回报两线程 → 启动调度线程
 * - @PreDestroy：置 Stopper 停机信号 → 关闭 manager 线程池 → 中断调度线程
 */
@Component
public class RunnerBootstrap {

    private static final Logger logger = LoggerFactory.getLogger(RunnerBootstrap.class);

    private final DataCompareExecutionMapper executionMapper;

    private final DataCompareTaskMapper taskMapper;

    private final CommandMapper commandMapper;

    private final TaskExecutionManager taskExecutionManager;

    private final Register register;

    private final Environment environment;

    private TaskSchedulerThread schedulerThread;

    @Autowired
    public RunnerBootstrap(DataCompareExecutionMapper executionMapper,
                           DataCompareTaskMapper taskMapper,
                           CommandMapper commandMapper,
                           TaskExecutionManager taskExecutionManager,
                           Register register,
                           Environment environment) {
        this.executionMapper = executionMapper;
        this.taskMapper = taskMapper;
        this.commandMapper = commandMapper;
        this.taskExecutionManager = taskExecutionManager;
        this.register = register;
        this.environment = environment;
    }

    @PostConstruct
    public void start() {
        // 注入 Spring 端口到公共配置，供执行节点 host:port 拼接（对照 dv initCommonProperties）
        String serverPort = environment.getProperty(CommonPropertyUtils.SERVER_PORT);
        if (serverPort != null) {
            CommonPropertyUtils.setValue(CommonPropertyUtils.SERVER_PORT, serverPort);
        }
        logger.info("runner bootstrap starting, server.port={}",
                CommonPropertyUtils.getString(CommonPropertyUtils.SERVER_PORT));

        // 启动清理：遗留执行实例标记 FAILED + 清理对应遗留命令（单节点 failover 退化实现）
        int orphanExecutions = executionMapper.markOrphanAsFailed();
        int orphanTasks = taskMapper.markRunningAsFailed();
        int staleCommands = commandMapper.deleteStaleStartCommands();
        logger.info("runner bootstrap cleanup: orphanExecutions={}, orphanTasks={}, staleCommands={}",
                orphanExecutions, orphanTasks, staleCommands);

        taskExecutionManager.start();

        schedulerThread = new TaskSchedulerThread(
                commandMapper, executionMapper, taskExecutionManager, register);
        schedulerThread.setDaemon(true);
        schedulerThread.start();
        logger.info("runner bootstrap started");
    }

    @PreDestroy
    public void stop() {
        logger.info("runner bootstrap stopping");
        Stopper.stop();
        if (schedulerThread != null) {
            schedulerThread.interrupt();
        }
        taskExecutionManager.close();
        logger.info("runner bootstrap stopped");
    }
}
