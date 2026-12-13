package com.data.woodpecker.service;

import com.data.woodpecker.entity.DataSource;
import com.data.woodpecker.entity.QualityTableConfig;
import com.data.woodpecker.mapper.DataSourceMapper;
import com.data.woodpecker.mapper.QualityTableConfigMapper;
import com.data.woodpecker.utils.ContextHolder;
import com.data.woodpecker.vo.DQTreeNodeVO;
import com.data.woodpecker.vo.GuideStepVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 质量元数据服务：数据源树组装 + 流程引导步骤（静态）。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class QualityMetaService {

    /** 数据质量配置流程引导（静态） */
    private static final List<GuideStepVO> GUIDE_STEPS = Arrays.asList(
            new GuideStepVO(1, "选择数据表", "从数据源中选择需要质量校验的目标表"),
            new GuideStepVO(2, "新建/选择质量监控任务", "创建监控任务或复用已有任务"),
            new GuideStepVO(3, "添加规则", "按模板或自定义方式添加质量规则"),
            new GuideStepVO(4, "设置告警订阅方", "配置异常告警通知对象与方式")
    );

    private final DataSourceMapper dataSourceMapper;
    private final QualityTableConfigMapper qualityTableConfigMapper;

    public List<GuideStepVO> guideSteps() {
        return GUIDE_STEPS;
    }

    /**
     * 组装数据源树：数据源 -> 库 -> 已配置表数。
     * 数据源节点来自 data_source，库/表计数来自 quality_table_config 分组。
     */
    public List<DQTreeNodeVO> datasourceTree() {
        Long ws = ContextHolder.getWorkspaceId();

        // 已配置表：datasourceId -> databaseName -> 表数
        Map<String, Map<String, Integer>> configTree = new LinkedHashMap<>();
        List<QualityTableConfig> configs = qualityTableConfigMapper.selectByParams(ws, null);
        for (QualityTableConfig c : configs) {
            String dsId = c.getDatasourceId() == null ? "" : c.getDatasourceId();
            String db = c.getDatabaseName() == null ? "default" : c.getDatabaseName();
            configTree.computeIfAbsent(dsId, k -> new LinkedHashMap<>()).merge(db, 1, Integer::sum);
        }

        // 数据源节点（含未配置表的数据源，count 取已配置表总数）
        DataSource query = new DataSource();
        query.setWorkspaceId(ws);
        List<DataSource> dataSources = dataSourceMapper.selectByParams(query);

        List<DQTreeNodeVO> result = new ArrayList<>();
        for (DataSource ds : dataSources) {
            DQTreeNodeVO dsNode = new DQTreeNodeVO();
            dsNode.setId(ds.getDatasourceId());
            dsNode.setLabel(ds.getDatasourceName());
            dsNode.setType("datasource");

            Map<String, Integer> dbMap = configTree.getOrDefault(ds.getDatasourceId(), new LinkedHashMap<>());
            List<DQTreeNodeVO> children = new ArrayList<>();
            int tableCount = 0;
            for (Map.Entry<String, Integer> e : dbMap.entrySet()) {
                DQTreeNodeVO dbNode = new DQTreeNodeVO();
                dbNode.setId(ds.getDatasourceId() + "_" + e.getKey());
                dbNode.setLabel(e.getKey());
                dbNode.setType("database");
                dbNode.setCount(e.getValue());
                children.add(dbNode);
                tableCount += e.getValue();
            }
            dsNode.setChildren(children);
            dsNode.setCount(tableCount);
            result.add(dsNode);
        }
        return result;
    }
}
