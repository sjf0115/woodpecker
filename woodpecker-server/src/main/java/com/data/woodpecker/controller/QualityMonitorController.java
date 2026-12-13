package com.data.woodpecker.controller;

import com.data.woodpecker.common.Result;
import com.data.woodpecker.converter.QualityMonitorConverter;
import com.data.woodpecker.dto.QualityMonitorParam;
import com.data.woodpecker.dto.QualityMonitorRequest;
import com.data.woodpecker.service.QualityMonitorService;
import com.data.woodpecker.vo.QualityMonitorVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 质量监控任务管理接口。
 */
@Slf4j
@RestController
@RequestMapping("/api/quality/monitor")
@RequiredArgsConstructor
public class QualityMonitorController {

    private final QualityMonitorService qualityMonitorService;

    @PostMapping("/list")
    public Result<List<QualityMonitorVO>> list(@RequestBody(required = false) QualityMonitorParam param) {
        return Result.success(QualityMonitorConverter.dto2voList(qualityMonitorService.list(param)));
    }

    @GetMapping("/{id}/detail")
    public Result<QualityMonitorVO> detail(@PathVariable("id") Long id) {
        return Result.success(QualityMonitorConverter.dto2vo(qualityMonitorService.detail(id)));
    }

    @PostMapping
    public Result<QualityMonitorVO> create(@RequestBody QualityMonitorRequest request) {
        try {
            return Result.success(QualityMonitorConverter.dto2vo(qualityMonitorService.create(request)));
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public Result<Integer> update(@PathVariable("id") Long id, @RequestBody QualityMonitorRequest request) {
        try {
            return Result.success(qualityMonitorService.update(id, request));
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/{id}/status")
    public Result<Integer> updateStatus(@PathVariable("id") Long id, @RequestParam Integer status) {
        try {
            return Result.success(qualityMonitorService.updateStatus(id, status));
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public Result<Integer> delete(@PathVariable("id") Long id) {
        try {
            return Result.success(qualityMonitorService.delete(id));
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }
}
