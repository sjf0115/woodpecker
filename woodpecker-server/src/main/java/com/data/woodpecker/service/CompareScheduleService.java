package com.data.woodpecker.service;

import com.data.woodpecker.dto.CompareScheduleRequest;
import com.data.woodpecker.entity.DataCompareSchedule;
import com.data.woodpecker.entity.DataCompareTask;
import com.data.woodpecker.entity.User;
import com.data.woodpecker.mapper.DataCompareScheduleMapper;
import com.data.woodpecker.mapper.DataCompareTaskMapper;
import com.data.woodpecker.runner.quartz.CompareScheduleJob;
import com.data.woodpecker.runner.quartz.QuartzExecutors;
import com.data.woodpecker.runner.quartz.ScheduleJobInfo;
import com.data.woodpecker.utils.ContextHolder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 定时对比调度服务（对照 DataVines JobScheduleService）。
 *
 * CRUD + 启停（status 切换时向 Quartz 注册/摘除作业）+ cron 预览。
 * RAMJobStore 不持久化，实现 ApplicationRunner 在应用启动后从 data_compare_schedule
 * 重注册所有 status=1 的调度，保证重启后定时任务恢复。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CompareScheduleService implements ApplicationRunner {

    private final DataCompareScheduleMapper scheduleMapper;
    private final DataCompareTaskMapper taskMapper;
    private final QuartzExecutors quartzExecutors;

    /**
     * 应用启动后重注册所有启用中的调度（RAMJobStore 重启丢失，需从 DB 恢复）
     */
    @Override
    public void run(ApplicationArguments args) {
        List<DataCompareSchedule> enabledList = scheduleMapper.findAllEnabled();
        if (enabledList == null || enabledList.isEmpty()) {
            log.info("无启用中的定时对比调度，跳过重注册");
            return;
        }
        int ok = 0;
        for (DataCompareSchedule schedule : enabledList) {
            try {
                registerToQuartz(schedule);
                ok++;
            } catch (Exception e) {
                log.error("重注册定时对比调度失败, scheduleId: {}, taskId: {}, cron: {}",
                        schedule.getId(), schedule.getTaskId(), schedule.getCronExpression(), e);
            }
        }
        log.info("定时对比调度重注册完成, 成功: {}/{}", ok, enabledList.size());
    }

    /**
     * 调度列表（联表填充任务名/模式，启用中的计算下次触发时间）
     */
    public List<DataCompareSchedule> listSchedules() {
        List<DataCompareSchedule> list = scheduleMapper.findAllByWorkspace(ContextHolder.getWorkspaceId());
        if (list != null) {
            for (DataCompareSchedule schedule : list) {
                fillNextFireTime(schedule);
            }
        }
        return list;
    }

    public DataCompareSchedule getSchedule(Long id) {
        DataCompareSchedule schedule = scheduleMapper.findById(id);
        if (schedule == null) {
            throw new IllegalArgumentException("调度记录不存在: " + id);
        }
        fillNextFireTime(schedule);
        return schedule;
    }

    /**
     * 新建调度：校验任务存在 + cron 合法 + 一任务一调度；status=1 时立即注册到 Quartz
     */
    public DataCompareSchedule createSchedule(CompareScheduleRequest request) {
        validate(request);
        DataCompareTask task = taskMapper.findById(request.getTaskId());
        if (task == null) {
            throw new IllegalArgumentException("对比任务不存在: " + request.getTaskId());
        }
        if (scheduleMapper.findByTaskId(request.getTaskId()) != null) {
            throw new IllegalStateException("该对比任务已存在定时调度，请直接编辑: " + request.getTaskId());
        }

        DataCompareSchedule schedule = new DataCompareSchedule();
        schedule.setWorkspaceId(ContextHolder.getWorkspaceId());
        schedule.setTaskId(request.getTaskId());
        schedule.setCronExpression(request.getCronExpression().trim());
        schedule.setStatus(request.getStatus() == null ? 0 : request.getStatus());
        schedule.setStartTime(request.getStartTime());
        schedule.setEndTime(request.getEndTime());
        schedule.setCreator(currentUsername());
        scheduleMapper.insert(schedule);

        if (schedule.getStatus() != null && schedule.getStatus() == 1) {
            registerToQuartz(schedule);
        }
        log.info("创建定时对比调度成功, id: {}, taskId: {}, cron: {}, status: {}",
                schedule.getId(), schedule.getTaskId(), schedule.getCronExpression(), schedule.getStatus());
        fillNextFireTime(schedule);
        return schedule;
    }

    /**
     * 编辑调度：更新 cron/起止时间；启用中则同步刷新 Quartz 触发器
     */
    public DataCompareSchedule updateSchedule(CompareScheduleRequest request) {
        if (request.getId() == null) {
            throw new IllegalArgumentException("调度记录 ID 不能为空");
        }
        DataCompareSchedule existing = scheduleMapper.findById(request.getId());
        if (existing == null) {
            throw new IllegalArgumentException("调度记录不存在: " + request.getId());
        }
        if (StringUtils.isBlank(request.getCronExpression())
                || !quartzExecutors.isValid(request.getCronExpression().trim())) {
            throw new IllegalArgumentException("cron 表达式非法: " + request.getCronExpression());
        }

        existing.setCronExpression(request.getCronExpression().trim());
        if (request.getStartTime() != null) {
            existing.setStartTime(request.getStartTime());
        }
        if (request.getEndTime() != null) {
            existing.setEndTime(request.getEndTime());
        }
        scheduleMapper.update(existing);

        if (existing.getStatus() != null && existing.getStatus() == 1) {
            registerToQuartz(existing);
        }
        log.info("更新定时对比调度成功, id: {}, cron: {}", existing.getId(), existing.getCronExpression());
        fillNextFireTime(existing);
        return existing;
    }

    /**
     * 启停切换：status=1 注册到 Quartz，status=0 从 Quartz 摘除
     */
    public DataCompareSchedule updateStatus(Long id, Integer status) {
        if (status == null || (status != 0 && status != 1)) {
            throw new IllegalArgumentException("状态值非法（仅 0-停用 / 1-启用）: " + status);
        }
        DataCompareSchedule schedule = scheduleMapper.findById(id);
        if (schedule == null) {
            throw new IllegalArgumentException("调度记录不存在: " + id);
        }
        scheduleMapper.updateStatus(id, status);
        schedule.setStatus(status);
        if (status == 1) {
            registerToQuartz(schedule);
        } else {
            unregisterFromQuartz(schedule);
        }
        log.info("切换定时对比调度状态, id: {}, status: {}", id, status);
        fillNextFireTime(schedule);
        return schedule;
    }

    /**
     * 删除调度：先从 Quartz 摘除再删库
     */
    public void deleteSchedule(Long id) {
        DataCompareSchedule schedule = scheduleMapper.findById(id);
        if (schedule == null) {
            throw new IllegalArgumentException("调度记录不存在: " + id);
        }
        unregisterFromQuartz(schedule);
        scheduleMapper.deleteById(id);
        log.info("删除定时对比调度, id: {}, taskId: {}", id, schedule.getTaskId());
    }

    /**
     * 预览 cron 未来触发时间（默认 10 次）
     */
    public List<String> previewCron(String cronExpression, Integer numTimes) {
        if (StringUtils.isBlank(cronExpression)) {
            throw new IllegalArgumentException("cron 表达式不能为空");
        }
        int times = (numTimes == null || numTimes <= 0) ? 10 : numTimes;
        return quartzExecutors.listFutureCronRunTimes(cronExpression.trim(), times);
    }

    // ==================== 内部方法 ====================

    private void registerToQuartz(DataCompareSchedule schedule) {
        ScheduleJobInfo jobInfo = new ScheduleJobInfo(
                schedule.getId(), schedule.getTaskId(), schedule.getCronExpression(),
                schedule.getStartTime(), schedule.getEndTime());
        try {
            quartzExecutors.addJob(CompareScheduleJob.class, jobInfo);
        } catch (Exception e) {
            throw new IllegalStateException("注册定时调度到 Quartz 失败: " + e.getMessage(), e);
        }
    }

    private void unregisterFromQuartz(DataCompareSchedule schedule) {
        ScheduleJobInfo jobInfo = new ScheduleJobInfo(
                schedule.getId(), schedule.getTaskId(), schedule.getCronExpression(),
                schedule.getStartTime(), schedule.getEndTime());
        quartzExecutors.deleteJob(jobInfo);
    }

    /** 启用中的调度计算下次触发时间（取 cron 预览首个），停用则留空 */
    private void fillNextFireTime(DataCompareSchedule schedule) {
        if (schedule == null || schedule.getStatus() == null || schedule.getStatus() != 1) {
            return;
        }
        try {
            List<String> times = quartzExecutors.listFutureCronRunTimes(schedule.getCronExpression(), 1);
            if (times != null && !times.isEmpty()) {
                schedule.setNextFireTime(times.get(0));
            }
        } catch (Exception e) {
            log.warn("计算下次触发时间失败, scheduleId: {}, cron: {}",
                    schedule.getId(), schedule.getCronExpression());
        }
    }

    private void validate(CompareScheduleRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("请求体不能为空");
        }
        if (request.getTaskId() == null) {
            throw new IllegalArgumentException("对比任务不能为空");
        }
        if (StringUtils.isBlank(request.getCronExpression())) {
            throw new IllegalArgumentException("cron 表达式不能为空");
        }
        if (!quartzExecutors.isValid(request.getCronExpression().trim())) {
            throw new IllegalArgumentException("cron 表达式非法: " + request.getCronExpression());
        }
        if (request.getStartTime() != null && request.getEndTime() != null
                && request.getEndTime().isBefore(request.getStartTime())) {
            throw new IllegalArgumentException("生效结束时间不能早于开始时间");
        }
    }

    /** 当前登录用户名（userId），未登录回退 system */
    private String currentUsername() {
        User user = ContextHolder.getUser();
        return (user != null && StringUtils.isNotBlank(user.getUserId())) ? user.getUserId() : "system";
    }
}
