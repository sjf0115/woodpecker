package com.data.woodpecker.runner.quartz;

import com.data.woodpecker.service.DataCompareService;
import com.woodpecker.common.utils.DateUtils;
import org.quartz.JobDataMap;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDateTime;

/**
 * 对比任务定时调度作业（对照 DataVines DataQualityScheduleJob）。
 *
 * Trigger 到点触发 → 取 taskId 与计划触发时间 → 调 executeTask(taskId, SCHEDULE, scheduleTime)。
 * Spring Boot Quartz 的 SpringBeanJobFactory 支持 Job 内 @Autowired 注入 Service。
 *
 * 并发防重由 executeTask 内部保证：若该任务已有 PENDING/RUNNING 执行，本次触发抛异常被吞并记日志，
 * 不影响后续周期调度（对照 dv misfire DoNothing 语义）。
 */
public class CompareScheduleJob implements org.quartz.Job {

    private static final Logger logger = LoggerFactory.getLogger(CompareScheduleJob.class);

    @Autowired
    private DataCompareService dataCompareService;

    @Override
    public void execute(JobExecutionContext context) throws JobExecutionException {
        JobDataMap dataMap = context.getJobDetail().getJobDataMap();
        Long taskId = dataMap.getLong(QuartzExecutors.TASK_ID);

        LocalDateTime scheduleTime = DateUtils.date2LocalDateTime(context.getScheduledFireTime());
        LocalDateTime fireTime = DateUtils.date2LocalDateTime(context.getFireTime());
        logger.info("compare schedule fire, taskId: {}, scheduleTime: {}, fireTime: {}",
                taskId, scheduleTime, fireTime);

        try {
            dataCompareService.executeTask(taskId, "SCHEDULE", scheduleTime);
        } catch (Exception e) {
            // 并发防重/校验失败：记录并跳过本次触发，不影响后续调度
            logger.warn("compare schedule execute skipped, taskId: {}, reason: {}", taskId, e.getMessage());
        }
    }
}
