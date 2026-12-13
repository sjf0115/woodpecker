package com.data.woodpecker.controller;

import com.data.woodpecker.common.Result;
import com.data.woodpecker.converter.QualityTableConfigConverter;
import com.data.woodpecker.dto.QualityTableConfigParam;
import com.data.woodpecker.dto.QualityTableConfigRequest;
import com.data.woodpecker.service.QualityTableConfigService;
import com.data.woodpecker.vo.QualityTableConfigVO;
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
 * 按表质量配置管理接口。
 */
@Slf4j
@RestController
@RequestMapping("/api/quality/table-config")
@RequiredArgsConstructor
public class QualityTableConfigController {

    private final QualityTableConfigService qualityTableConfigService;

    @PostMapping("/list")
    public Result<List<QualityTableConfigVO>> list(@RequestBody(required = false) QualityTableConfigParam param) {
        return Result.success(QualityTableConfigConverter.dto2voList(qualityTableConfigService.list(param)));
    }

    @GetMapping("/{id}/detail")
    public Result<QualityTableConfigVO> detail(@PathVariable("id") Long id) {
        return Result.success(QualityTableConfigConverter.dto2vo(qualityTableConfigService.detail(id)));
    }

    @PostMapping
    public Result<QualityTableConfigVO> create(@RequestBody QualityTableConfigRequest request) {
        try {
            return Result.success(QualityTableConfigConverter.dto2vo(qualityTableConfigService.create(request)));
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public Result<Integer> update(@PathVariable("id") Long id, @RequestBody QualityTableConfigRequest request) {
        try {
            return Result.success(qualityTableConfigService.update(id, request));
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public Result<Integer> delete(@PathVariable("id") Long id) {
        try {
            return Result.success(qualityTableConfigService.delete(id));
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }
}
