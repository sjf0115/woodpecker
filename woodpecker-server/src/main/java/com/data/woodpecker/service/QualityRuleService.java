package com.data.woodpecker.service;

import com.data.woodpecker.converter.QualityRuleConverter;
import com.data.woodpecker.dto.QualityRuleDTO;
import com.data.woodpecker.dto.QualityRuleParam;
import com.data.woodpecker.dto.QualityRuleRequest;
import com.data.woodpecker.entity.QualityRule;
import com.data.woodpecker.mapper.QualityRuleMapper;
import com.data.woodpecker.utils.ContextHolder;
import com.woodpecker.common.exception.WoodpeckerException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 质量规则服务（CRUD + 列表查询）。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class QualityRuleService {

    private static final String DEFAULT_USER = "system";

    private final QualityRuleMapper qualityRuleMapper;

    public List<QualityRuleDTO> list(QualityRuleParam param) {
        List<QualityRule> list = qualityRuleMapper.selectByParams(ContextHolder.getWorkspaceId(), param);
        return QualityRuleConverter.do2dtoList(list);
    }

    public QualityRuleDTO detail(Long id) {
        QualityRule rule = qualityRuleMapper.findById(id);
        if (rule == null) {
            throw new WoodpeckerException("规则不存在");
        }
        return QualityRuleConverter.do2dto(rule);
    }

    public QualityRuleDTO create(QualityRuleRequest request) {
        if (StringUtils.isBlank(request.getName())) {
            throw new WoodpeckerException("规则名称不能为空");
        }
        QualityRule rule = QualityRuleConverter.request2do(request);
        rule.setWorkspaceId(ContextHolder.getWorkspaceId());
        if (StringUtils.isBlank(rule.getLevel())) {
            rule.setLevel("weak");
        }
        if (rule.getEnabled() == null) {
            rule.setEnabled(Boolean.TRUE);
        }
        rule.setCreator(DEFAULT_USER);
        rule.setModifier(DEFAULT_USER);
        qualityRuleMapper.insertSelective(rule);
        return QualityRuleConverter.do2dto(rule);
    }

    public int update(Long id, QualityRuleRequest request) {
        QualityRule existing = qualityRuleMapper.findById(id);
        if (existing == null) {
            throw new WoodpeckerException("规则不存在");
        }
        QualityRule rule = QualityRuleConverter.request2do(request);
        rule.setId(id);
        rule.setModifier(DEFAULT_USER);
        return qualityRuleMapper.updateByIdSelective(rule);
    }

    public int delete(Long id) {
        QualityRule existing = qualityRuleMapper.findById(id);
        if (existing == null) {
            throw new WoodpeckerException("规则不存在");
        }
        return qualityRuleMapper.deleteById(id);
    }

    /** 启用/停用规则 */
    public int updateEnabled(Long id, Boolean enabled) {
        QualityRule rule = new QualityRule();
        rule.setId(id);
        rule.setEnabled(enabled);
        rule.setModifier(DEFAULT_USER);
        return qualityRuleMapper.updateByIdSelective(rule);
    }
}
