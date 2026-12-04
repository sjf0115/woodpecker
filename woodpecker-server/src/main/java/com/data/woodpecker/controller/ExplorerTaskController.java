package com.data.woodpecker.controller;

import com.data.woodpecker.common.Result;
import com.data.woodpecker.entity.ExplorerTask;
import com.data.woodpecker.service.ExplorerTaskService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/task")
@RequiredArgsConstructor
public class ExplorerTaskController {
    @Autowired
    private final ExplorerTaskService taskService;
    
    @PostMapping("/create")
    public Result<ExplorerTask> createTask(@RequestBody ExplorerTask task) {
        return Result.success(taskService.createTask(task));
    }
    
    @GetMapping("/list")
    public Result<List<ExplorerTask>> getTasks() {
        return Result.success(taskService.getAllTasks());
    }
}
