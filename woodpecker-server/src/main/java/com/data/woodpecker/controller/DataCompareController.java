package com.data.woodpecker.controller;

import com.data.woodpecker.common.Result;
import com.data.woodpecker.dto.CompareTaskCreateRequest;
import com.data.woodpecker.entity.DataCompareExecution;
import com.data.woodpecker.entity.DataCompareTask;
import com.data.woodpecker.service.DataCompareService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 数据对比任务 API
 */
@RestController
@RequestMapping("/api/compare")
@RequiredArgsConstructor
public class DataCompareController {

    private final DataCompareService dataCompareService;

    /**
     * 新建对比任务
     */
    @PostMapping("/create")
    public Result<DataCompareTask> create(@RequestBody CompareTaskCreateRequest request) {
        try {
            return Result.success(dataCompareService.createTask(request));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 对比任务列表
     */
    @GetMapping("/list")
    public Result<List<DataCompareTask>> list() {
        return Result.success(dataCompareService.listTasks());
    }

    /**
     * 任务详情（含 config_json，供编辑/脚本模式回显）
     */
    @GetMapping("/{id}")
    public Result<DataCompareTask> detail(@PathVariable Long id) {
        try {
            return Result.success(dataCompareService.getTask(id));
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 立即执行，返回执行记录 ID
     */
    @PostMapping("/{id}/execute")
    public Result<Long> execute(@PathVariable Long id) {
        try {
            return Result.success(dataCompareService.executeTask(id));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 执行记录列表（taskId 可选，不传返回最近 50 条）
     */
    @GetMapping("/executions")
    public Result<List<DataCompareExecution>> executions(@RequestParam(required = false) Long taskId) {
        return Result.success(dataCompareService.listExecutions(taskId));
    }

    /**
     * 执行结果：概况 + 字段级结果 + Diff 明细
     */
    @GetMapping("/execution/{executionId}/result")
    public Result<Map<String, Object>> executionResult(@PathVariable Long executionId) {
        try {
            return Result.success(dataCompareService.getExecutionResult(executionId));
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 解析 SELECT SQL 的输出字段，供 SQL 模式自动填充对比字段
     */
    @PostMapping("/parse-sql")
    public Result<List<String>> parseSql(@RequestBody Map<String, String> body) {
        try {
            return Result.success(dataCompareService.parseSqlColumns(body.get("sql")));
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        }
    }
}

