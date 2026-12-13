package com.data.woodpecker.controller;

import com.data.woodpecker.common.Result;
import com.data.woodpecker.service.QualityMetaService;
import com.data.woodpecker.service.QualityRunRecordService;
import com.data.woodpecker.converter.QualityRunRecordConverter;
import com.data.woodpecker.dto.QualityRunRecordParam;
import com.data.woodpecker.vo.DQTreeNodeVO;
import com.data.woodpecker.vo.DashboardVO;
import com.data.woodpecker.vo.GuideStepVO;
import com.data.woodpecker.vo.QualityRunRecordVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 质量元数据 / 大盘 / 运行记录（只读）接口。
 */
@Slf4j
@RestController
@RequestMapping("/api/quality")
@RequiredArgsConstructor
public class QualityMetaController {

    private final QualityMetaService qualityMetaService;
    private final QualityRunRecordService qualityRunRecordService;

    /** 数据源树（列表页左侧通用） */
    @GetMapping("/tree")
    public Result<List<DQTreeNodeVO>> tree() {
        return Result.success(qualityMetaService.datasourceTree());
    }

    /** 流程引导步骤 */
    @GetMapping("/guide-steps")
    public Result<List<GuideStepVO>> guideSteps() {
        return Result.success(qualityMetaService.guideSteps());
    }

    /** 质量大盘聚合数据 */
    @GetMapping("/dashboard")
    public Result<DashboardVO> dashboard(@RequestParam(required = false) String time,
                                         @RequestParam(required = false) String datasource) {
        return Result.success(qualityRunRecordService.dashboard());
    }

    /** 运行记录列表 */
    @PostMapping("/run-record/list")
    public Result<List<QualityRunRecordVO>> runRecords(@RequestBody(required = false) QualityRunRecordParam param) {
        return Result.success(QualityRunRecordConverter.dto2voList(qualityRunRecordService.list(param)));
    }
}
