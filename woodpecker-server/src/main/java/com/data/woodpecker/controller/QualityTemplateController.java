package com.data.woodpecker.controller;

import com.data.woodpecker.common.Result;
import com.data.woodpecker.converter.QualityTemplateConverter;
import com.data.woodpecker.dto.QualityTemplateParam;
import com.data.woodpecker.dto.QualityTemplateRequest;
import com.data.woodpecker.service.QualityTemplateService;
import com.data.woodpecker.vo.QualityTemplateVO;
import com.data.woodpecker.vo.TemplateApplyVO;
import com.data.woodpecker.vo.TemplateCategoryVO;
import com.data.woodpecker.vo.TemplateStatsVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 质量规则模板管理接口。
 */
@Slf4j
@RestController
@RequestMapping("/api/quality/template")
@RequiredArgsConstructor
public class QualityTemplateController {

    private final QualityTemplateService qualityTemplateService;

    @PostMapping("/list")
    public Result<List<QualityTemplateVO>> list(@RequestBody(required = false) QualityTemplateParam param) {
        return Result.success(QualityTemplateConverter.dto2voList(qualityTemplateService.list(param)));
    }

    @GetMapping("/categories")
    public Result<List<TemplateCategoryVO>> categories() {
        return Result.success(qualityTemplateService.categories());
    }

    @GetMapping("/stats")
    public Result<TemplateStatsVO> stats() {
        return Result.success(qualityTemplateService.stats());
    }

    @GetMapping("/apply-list")
    public Result<List<TemplateApplyVO>> applyList() {
        return Result.success(qualityTemplateService.applyList());
    }

    @GetMapping("/{id}/detail")
    public Result<QualityTemplateVO> detail(@PathVariable("id") Long id) {
        return Result.success(QualityTemplateConverter.dto2vo(qualityTemplateService.detail(id)));
    }

    @PostMapping
    public Result<QualityTemplateVO> create(@RequestBody QualityTemplateRequest request) {
        try {
            return Result.success(QualityTemplateConverter.dto2vo(qualityTemplateService.create(request)));
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public Result<Integer> update(@PathVariable("id") Long id, @RequestBody QualityTemplateRequest request) {
        try {
            return Result.success(qualityTemplateService.update(id, request));
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public Result<Integer> delete(@PathVariable("id") Long id) {
        try {
            return Result.success(qualityTemplateService.delete(id));
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }
}
