package com.data.woodpecker.runner.quartz;

import com.woodpecker.common.utils.DateUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.quartz.CronExpression;
import org.quartz.CronTrigger;
import org.quartz.Job;
import org.quartz.JobDetail;
import org.quartz.JobKey;
import org.quartz.Scheduler;
import org.quartz.SchedulerException;
import org.quartz.TriggerKey;
import org.quartz.TriggerUtils;
import org.quartz.impl.triggers.CronTriggerImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.ParseException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.stream.Collectors;

import static org.quartz.CronScheduleBuilder.cronSchedule;
import static org.quartz.JobBuilder.newJob;
import static org.quartz.TriggerBuilder.newTrigger;

/**
 * Quartz 调度执行器（迁移自 DataVines QuartzExecutors，主体骨架逐段保留）。
 *
 * RAMJobStore（Spring Boot 默认，不持久化）：进程重启后调度丢失，
 * 由 CompareScheduleService 的 ApplicationRunner 在启动时从 data_compare_schedule 重注册所有 enabled 调度。
 *
 * jobName = compare_schedule_job_{scheduleId}，groupName = compare_schedule_group_{taskId}；
 * misfire 策略 DoNothing（错过的触发不补跑，等待下一次周期）。
 */
@Slf4j
@Service
public class QuartzExecutors {

    /** JobDataMap 键：对比任务 ID */
    public static final String TASK_ID = "taskId";

    /** JobDataMap 键：调度记录 ID */
    public static final String SCHEDULE_ID = "scheduleId";

    private static final String JOB_NAME_PREFIX = "compare_schedule_job_";

    private static final String JOB_GROUP_PREFIX = "compare_schedule_group_";

    @Autowired
    private Scheduler scheduler;

    private final ReadWriteLock lock = new ReentrantReadWriteLock();

    /**
     * 注册/更新调度作业：作业已存在则更新 JobDataMap 与触发器（cron 变化时 reschedule）
     */
    public void addJob(Class<? extends Job> clazz, final ScheduleJobInfo schedule) throws ParseException {
        String jobGroupName = buildJobGroupName(schedule);
        String jobName = buildJobName(schedule);

        Map<String, Object> jobDataMap = buildDataMap(schedule);
        String cronExpression = schedule.getCronExpression();
        if (!isValid(cronExpression)) {
            throw new IllegalArgumentException("cron 表达式非法: " + cronExpression);
        }

        Date startDate = schedule.getStartTime() == null ? null : buildDate(schedule.getStartTime());
        Date endDate = schedule.getEndTime() == null ? null : buildDate(schedule.getEndTime());

        lock.writeLock().lock();
        try {
            JobKey jobKey = new JobKey(jobName, jobGroupName);
            JobDetail jobDetail;
            // add a task (if this task already exists, return this task directly)
            if (scheduler.checkExists(jobKey)) {
                jobDetail = scheduler.getJobDetail(jobKey);
                jobDetail.getJobDataMap().putAll(jobDataMap);
            } else {
                jobDetail = newJob(clazz).withIdentity(jobKey).build();
                jobDetail.getJobDataMap().putAll(jobDataMap);
                scheduler.addJob(jobDetail, false, true);
                log.info("Add job, job name: {}, group name: {}", jobName, jobGroupName);
            }

            TriggerKey triggerKey = new TriggerKey(jobName, jobGroupName);

            // misfire DoNothing：错过的触发不补跑，等待下一次周期
            org.quartz.CronScheduleBuilder scheduleBuilder =
                    cronSchedule(cronExpression).withMisfireHandlingInstructionDoNothing();
            org.quartz.TriggerBuilder<CronTrigger> triggerBuilder = newTrigger()
                    .withIdentity(triggerKey)
                    .withSchedule(scheduleBuilder)
                    .forJob(jobDetail);
            if (startDate != null) {
                triggerBuilder.startAt(startDate);
            } else {
                triggerBuilder.startNow();
            }
            if (endDate != null) {
                triggerBuilder.endAt(endDate);
            }
            CronTrigger cronTrigger = triggerBuilder.build();

            if (scheduler.checkExists(triggerKey)) {
                // update scheduler trigger when scheduler cycle changes
                CronTrigger oldCronTrigger = (CronTrigger) scheduler.getTrigger(triggerKey);
                String oldCronExpression = oldCronTrigger.getCronExpression();
                if (!StringUtils.equalsIgnoreCase(cronExpression, oldCronExpression)) {
                    scheduler.rescheduleJob(triggerKey, cronTrigger);
                    log.info("reschedule job trigger, triggerName: {}, cronExpression: {}", jobName, cronExpression);
                }
            } else {
                scheduler.scheduleJob(cronTrigger);
                log.info("schedule job trigger, triggerName: {}, cronExpression: {}, startDate: {}, endDate: {}",
                        jobName, cronExpression, startDate, endDate);
            }
        } catch (Exception e) {
            log.error("add job failed", e);
            throw new RuntimeException("add job failed", e);
        } finally {
            lock.writeLock().unlock();
        }
    }

    /**
     * 删除调度作业
     */
    public boolean deleteJob(ScheduleJobInfo schedule) {
        lock.writeLock().lock();
        String jobName = buildJobName(schedule);
        String jobGroupName = buildJobGroupName(schedule);
        JobKey jobKey = new JobKey(jobName, jobGroupName);
        try {
            if (scheduler.checkExists(jobKey)) {
                log.info("try to delete job, job name: {}, group name: {}", jobName, jobGroupName);
                return scheduler.deleteJob(jobKey);
            } else {
                return true;
            }
        } catch (SchedulerException e) {
            log.error("delete job : {} failed", jobName, e);
        } finally {
            lock.writeLock().unlock();
        }
        return false;
    }

    public boolean isValid(String cronExpression) {
        return StringUtils.isNotBlank(cronExpression) && CronExpression.isValidExpression(cronExpression);
    }

    /**
     * 预览未来 numTimes 次触发时间
     */
    public List<String> listFutureCronRunTimes(String cronExpression, Integer numTimes) {
        if (!isValid(cronExpression)) {
            throw new IllegalArgumentException("cron 表达式非法: " + cronExpression);
        }
        CronTriggerImpl cronTrigger = new CronTriggerImpl();
        try {
            cronTrigger.setCronExpression(cronExpression);
        } catch (ParseException e) {
            throw new IllegalArgumentException("cron 表达式非法: " + cronExpression);
        }
        List<Date> computedFireTimeList = TriggerUtils.computeFireTimes(cronTrigger, null, numTimes);
        return computedFireTimeList == null || computedFireTimeList.isEmpty()
                ? new ArrayList<>()
                : computedFireTimeList.stream().map(DateUtils::dateToString).collect(Collectors.toList());
    }

    private static String buildJobName(ScheduleJobInfo schedule) {
        return JOB_NAME_PREFIX + schedule.getId();
    }

    private static String buildJobGroupName(ScheduleJobInfo schedule) {
        return JOB_GROUP_PREFIX + schedule.getTaskId();
    }

    private static Map<String, Object> buildDataMap(ScheduleJobInfo schedule) {
        Map<String, Object> dataMap = new HashMap<>();
        dataMap.put(SCHEDULE_ID, schedule.getId());
        dataMap.put(TASK_ID, schedule.getTaskId());
        return dataMap;
    }

    private static Date buildDate(LocalDateTime localDateTime) {
        ZoneId zoneId = ZoneId.systemDefault();
        ZonedDateTime zonedDateTime = localDateTime.atZone(zoneId);
        Instant instant = zonedDateTime.toInstant();
        return Date.from(instant);
    }
}
