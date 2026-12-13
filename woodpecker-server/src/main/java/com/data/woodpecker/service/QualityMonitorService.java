package com.data.woodpecker.service;

import com.data.woodpecker.converter.QualityMonitorConverter;
import com.data.woodpecker.dto.QualityMonitorDTO;
import com.data.woodpecker.dto.QualityMonitorParam;
import com.data.woodpecker.dto.QualityMonitorRequest;
import com.data.woodpecker.entity.QualityMonitor;
import com.data.woodpecker.mapper.QualityMonitorMapper;
import com.data.woodpecker.utils.ContextHolder;
import com.woodpecker.common.exception.WoodpeckerException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 质量监控任务服务（CRUD + 列表查询，触发执行后续接入）。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class QualityMonitorService {

    private static final String DEFAULT_USER = "system";

    private final QualityMonitorMapper qualityMonitorMapper;

    public List<QualityMonitorDTO> list(QualityMonitorParam param) {
        List<QualityMonitor> list = qualityMonitorMapper.selectByParams(ContextHolder.getWorkspaceId(), param);
        return QualityMonitorConverter.do2dtoList(list);
    }

    public QualityMonitorDTO detail(Long id) {
        QualityMonitor monitor = qualityMonitorMapper.findById(id);
        if (monitor == null) {
            throw new WoodpeckerException("监控任务不存在");
        }
        return QualityMonitorConverter.do2dto(monitor);
    }

    public QualityMonitorDTO create(QualityMonitorRequest request) {
        if (StringUtils.isBlank(request.getName())) {
            throw new WoodpeckerException("监控名称不能为空");
        }
        QualityMonitor monitor = QualityMonitorConverter.request2do(request);
        monitor.setWorkspaceId(ContextHolder.getWorkspaceId());
        if (monitor.getStatus() == null) {
            monitor.setStatus(1);
        }
        monitor.setCreator(DEFAULT_USER);
        monitor.setModifier(DEFAULT_USER);
        qualityMonitorMapper.insertSelective(monitor);
        return QualityMonitorConverter.do2dto(monitor);
    }

    public int update(Long id, QualityMonitorRequest request) {
        QualityMonitor existing = qualityMonitorMapper.findById(id);
        if (existing == null) {
            throw new WoodpeckerException("监控任务不存在");
        }
        QualityMonitor monitor = QualityMonitorConverter.request2do(request);
        monitor.setId(id);
        monitor.setModifier(DEFAULT_USER);
        return qualityMonitorMapper.updateByIdSelective(monitor);
    }

    public int delete(Long id) {
        QualityMonitor existing = qualityMonitorMapper.findById(id);
        if (existing == null) {
            throw new WoodpeckerException("监控任务不存在");
        }
        return qualityMonitorMapper.deleteById(id);
    }

    /**
     * 更新监控状态（启用/停用）。
     * TODO 执行器接入后：启用时可注册调度/定时触发任务。
     */
    public int updateStatus(Long id, Integer status) {
        QualityMonitor monitor = new QualityMonitor();
        monitor.setId(id);
        monitor.setStatus(status);
        monitor.setModifier(DEFAULT_USER);
        return qualityMonitorMapper.updateByIdSelective(monitor);
    }
}
