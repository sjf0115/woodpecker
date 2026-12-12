package com.data.woodpecker.controller;

import com.data.woodpecker.common.Result;
import com.data.woodpecker.dto.CompareScheduleRequest;
import com.data.woodpecker.entity.DataCompareSchedule;
import com.data.woodpecker.service.CompareScheduleService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 定时对比调度 API
 */
@RestController
@RequestMapping("/api/compare/schedule")
@RequiredArgsConstructor
public class CompareScheduleController {

    private final CompareScheduleService compareScheduleService;

    /**
     * 调度列表
     */
    @GetMapping("/list")
    public Result<List<DataCompareSchedule>> list() {
        return Result.success(compareScheduleService.listSchedules());
    }

    /**
     * 调度详情
     */
    @GetMapping("/{id}")
    public Result<DataCompareSchedule> detail(@PathVariable Long id) {
        try {
            return Result.success(compareScheduleService.getSchedule(id));
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 新建调度
     */
    @PostMapping("/create")
    public Result<DataCompareSchedule> create(@RequestBody CompareScheduleRequest request) {
        try {
            return Result.success(compareScheduleService.createSchedule(request));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 编辑调度
     */
    @PutMapping("/update")
    public Result<DataCompareSchedule> update(@RequestBody CompareScheduleRequest request) {
        try {
            return Result.success(compareScheduleService.updateSchedule(request));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 启停切换：status=1 启用 / 0 停用
     */
    @PutMapping("/{id}/status")
    public Result<DataCompareSchedule> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        try {
            return Result.success(compareScheduleService.updateStatus(id, status));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 删除调度
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        try {
            compareScheduleService.deleteSchedule(id);
            return Result.success();
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 预览 cron 未来触发时间（默认 10 次）
     */
    @GetMapping("/preview-cron")
    public Result<List<String>> previewCron(@RequestParam String cron,
                                            @RequestParam(required = false) Integer numTimes) {
        try {
            return Result.success(compareScheduleService.previewCron(cron, numTimes));
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        }
    }
}
