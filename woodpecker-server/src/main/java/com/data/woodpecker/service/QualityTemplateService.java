package com.data.woodpecker.service;

import com.data.woodpecker.converter.QualityTemplateConverter;
import com.data.woodpecker.dto.QualityTemplateDTO;
import com.data.woodpecker.dto.QualityTemplateParam;
import com.data.woodpecker.dto.QualityTemplateRequest;
import com.data.woodpecker.entity.QualityTemplate;
import com.data.woodpecker.mapper.QualityRuleMapper;
import com.data.woodpecker.mapper.QualityTemplateMapper;
import com.data.woodpecker.utils.ContextHolder;
import com.data.woodpecker.vo.TemplateApplyVO;
import com.data.woodpecker.vo.TemplateCategoryVO;
import com.data.woodpecker.vo.TemplateStatsVO;
import com.woodpecker.common.exception.WoodpeckerException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 质量规则模板服务（画像平台分层风格：Request->DO->DTO，聚合视图在 Service 组装）。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class QualityTemplateService {

    private static final String DEFAULT_USER = "system";
    /** 固定展示的六大质量维度顺序 */
    private static final String[] DIMENSIONS = {"完整性", "准确性", "一致性", "时效性", "唯一性", "有效性"};

    private final QualityTemplateMapper qualityTemplateMapper;
    private final QualityRuleMapper qualityRuleMapper;

    /** 列表查询（转 DTO，供 Controller 转 VO） */
    public List<QualityTemplateDTO> list(QualityTemplateParam param) {
        List<QualityTemplate> list = qualityTemplateMapper.selectByParams(ContextHolder.getWorkspaceId(), param);
        return QualityTemplateConverter.do2dtoList(list);
    }

    public QualityTemplateDTO detail(Long id) {
        QualityTemplate template = qualityTemplateMapper.findById(id);
        if (template == null) {
            throw new WoodpeckerException("模板不存在");
        }
        return QualityTemplateConverter.do2dto(template);
    }

    public QualityTemplateDTO create(QualityTemplateRequest request) {
        if (StringUtils.isBlank(request.getName())) {
            throw new WoodpeckerException("模板名称不能为空");
        }
        QualityTemplate template = QualityTemplateConverter.request2do(request);
        template.setWorkspaceId(ContextHolder.getWorkspaceId());
        template.setRuleCount(0);
        template.setStatus(1);
        template.setCategory(StringUtils.isNotBlank(request.getCategory()) ? request.getCategory() : "custom");
        template.setCreator(DEFAULT_USER);
        template.setModifier(DEFAULT_USER);
        qualityTemplateMapper.insertSelective(template);
        return QualityTemplateConverter.do2dto(template);
    }

    public int update(Long id, QualityTemplateRequest request) {
        QualityTemplate existing = qualityTemplateMapper.findById(id);
        if (existing == null) {
            throw new WoodpeckerException("模板不存在");
        }
        QualityTemplate template = QualityTemplateConverter.request2do(request);
        template.setId(id);
        template.setModifier(DEFAULT_USER);
        return qualityTemplateMapper.updateByIdSelective(template);
    }

    public int delete(Long id) {
        QualityTemplate existing = qualityTemplateMapper.findById(id);
        if (existing == null) {
            throw new WoodpeckerException("模板不存在");
        }
        return qualityTemplateMapper.deleteById(id);
    }

    /**
     * 模板库左侧维度分类：全部 + 各维度模板数。
     */
    public List<TemplateCategoryVO> categories() {
        List<QualityTemplate> all = qualityTemplateMapper.selectByParams(ContextHolder.getWorkspaceId(), null);
        Map<String, Integer> countByDim = new LinkedHashMap<>();
        for (String d : DIMENSIONS) {
            countByDim.put(d, 0);
        }
        for (QualityTemplate t : all) {
            countByDim.merge(t.getDimension(), 1, Integer::sum);
        }
        List<TemplateCategoryVO> result = new ArrayList<>();
        result.add(new TemplateCategoryVO("全部", all.size()));
        countByDim.forEach((name, count) -> result.add(new TemplateCategoryVO(name, count)));
        return result;
    }

    /**
     * 模板库顶部统计。
     */
    public TemplateStatsVO stats() {
        List<QualityTemplate> all = qualityTemplateMapper.selectByParams(ContextHolder.getWorkspaceId(), null);
        TemplateStatsVO vo = new TemplateStatsVO();
        vo.setDimensionType("系统维度");
        vo.setRelatedTemplateCount(all.size());
        int ruleSum = 0;
        int system = 0;
        int custom = 0;
        for (QualityTemplate t : all) {
            ruleSum += t.getRuleCount() == null ? 0 : t.getRuleCount();
            if ("custom".equalsIgnoreCase(t.getCategory())) {
                custom++;
            } else {
                system++;
            }
        }
        vo.setRelatedRuleCount(ruleSum);
        vo.setSystemCount(system);
        vo.setCustomCount(custom);
        return vo;
    }

    /**
     * 按模板应用视图：模板 + 已应用目标表数（去重）。
     */
    public List<TemplateApplyVO> applyList() {
        Long ws = ContextHolder.getWorkspaceId();
        List<QualityTemplate> all = qualityTemplateMapper.selectByParams(ws, null);
        List<TemplateApplyVO> result = new ArrayList<>();
        for (QualityTemplate t : all) {
            TemplateApplyVO vo = new TemplateApplyVO();
            vo.setId(t.getId());
            vo.setName(t.getName());
            vo.setDimension(t.getDimension());
            vo.setRuleCount(t.getRuleCount());
            vo.setDesc(t.getDesc());
            vo.setAppliedTableCount(qualityRuleMapper.countDistinctTableByTemplateId(ws, t.getId()));
            result.add(vo);
        }
        return result;
    }
}
