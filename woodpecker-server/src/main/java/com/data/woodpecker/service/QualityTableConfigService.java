package com.data.woodpecker.service;

import com.data.woodpecker.converter.QualityTableConfigConverter;
import com.data.woodpecker.dto.QualityTableConfigDTO;
import com.data.woodpecker.dto.QualityTableConfigParam;
import com.data.woodpecker.dto.QualityTableConfigRequest;
import com.data.woodpecker.entity.QualityTableConfig;
import com.data.woodpecker.mapper.QualityRuleMapper;
import com.data.woodpecker.mapper.QualityTableConfigMapper;
import com.data.woodpecker.utils.ContextHolder;
import com.woodpecker.common.exception.WoodpeckerException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 按表质量配置服务（CRUD + 列表查询）。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class QualityTableConfigService {

    private final QualityTableConfigMapper qualityTableConfigMapper;
    private final QualityRuleMapper qualityRuleMapper;

    public List<QualityTableConfigDTO> list(QualityTableConfigParam param) {
        Long ws = ContextHolder.getWorkspaceId();
        List<QualityTableConfig> list = qualityTableConfigMapper.selectByParams(ws, param);
        return QualityTableConfigConverter.do2dtoList(list);
    }

    public QualityTableConfigDTO detail(Long id) {
        QualityTableConfig config = qualityTableConfigMapper.findById(id);
        if (config == null) {
            throw new WoodpeckerException("表配置不存在");
        }
        return QualityTableConfigConverter.do2dto(config);
    }

    public QualityTableConfigDTO create(QualityTableConfigRequest request) {
        if (StringUtils.isBlank(request.getTableName())) {
            throw new WoodpeckerException("表名不能为空");
        }
        QualityTableConfig config = QualityTableConfigConverter.request2do(request);
        config.setWorkspaceId(ContextHolder.getWorkspaceId());
        config.setEnabledRuleCount(0);
        config.setTotalRuleCount(0);
        qualityTableConfigMapper.insertSelective(config);
        return QualityTableConfigConverter.do2dto(config);
    }

    public int update(Long id, QualityTableConfigRequest request) {
        QualityTableConfig existing = qualityTableConfigMapper.findById(id);
        if (existing == null) {
            throw new WoodpeckerException("表配置不存在");
        }
        QualityTableConfig config = QualityTableConfigConverter.request2do(request);
        config.setId(id);
        return qualityTableConfigMapper.updateByIdSelective(config);
    }

    public int delete(Long id) {
        QualityTableConfig existing = qualityTableConfigMapper.findById(id);
        if (existing == null) {
            throw new WoodpeckerException("表配置不存在");
        }
        return qualityTableConfigMapper.deleteById(id);
    }

    /** 刷新指定表的启用规则数（执行器/规则变更后可调用） */
    public int refreshEnabledRuleCount(Long id) {
        QualityTableConfig existing = qualityTableConfigMapper.findById(id);
        if (existing == null) {
            throw new WoodpeckerException("表配置不存在");
        }
        int enabled = qualityRuleMapper.countEnabledByTable(existing.getWorkspaceId(), existing.getTableName());
        QualityTableConfig update = new QualityTableConfig();
        update.setId(id);
        update.setEnabledRuleCount(enabled);
        return qualityTableConfigMapper.updateByIdSelective(update);
    }
}
