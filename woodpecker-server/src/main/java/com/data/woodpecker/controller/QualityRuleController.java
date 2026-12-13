package com.data.woodpecker.controller;

import com.data.woodpecker.common.Result;
import com.data.woodpecker.converter.QualityRuleConverter;
import com.data.woodpecker.dto.QualityRuleParam;
import com.data.woodpecker.dto.QualityRuleRequest;
import com.data.woodpecker.service.QualityRuleService;
import com.data.woodpecker.vo.QualityRuleVO;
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
 * 质量规则管理接口。
 */
@Slf4j
@RestController
@RequestMapping("/api/quality/rule")
@RequiredArgsConstructor
public class QualityRuleController {

    private final QualityRuleService qualityRuleService;

    @PostMapping("/list")
    public Result<List<QualityRuleVO>> list(@RequestBody(required = false) QualityRuleParam param) {
        return Result.success(QualityRuleConverter.dto2voList(qualityRuleService.list(param)));
    }

    @GetMapping("/{id}/detail")
    public Result<QualityRuleVO> detail(@PathVariable("id") Long id) {
        return Result.success(QualityRuleConverter.dto2vo(qualityRuleService.detail(id)));
    }

    @PostMapping
    public Result<QualityRuleVO> create(@RequestBody QualityRuleRequest request) {
        try {
            return Result.success(QualityRuleConverter.dto2vo(qualityRuleService.create(request)));
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public Result<Integer> update(@PathVariable("id") Long id, @RequestBody QualityRuleRequest request) {
        try {
            return Result.success(qualityRuleService.update(id, request));
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/{id}/enabled")
    public Result<Integer> updateEnabled(@PathVariable("id") Long id, @RequestParam Boolean enabled) {
        try {
            return Result.success(qualityRuleService.updateEnabled(id, enabled));
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public Result<Integer> delete(@PathVariable("id") Long id) {
        try {
            return Result.success(qualityRuleService.delete(id));
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }
}
