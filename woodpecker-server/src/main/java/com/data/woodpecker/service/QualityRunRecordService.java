package com.data.woodpecker.service;

import com.data.woodpecker.converter.QualityRunRecordConverter;
import com.data.woodpecker.dto.QualityRunRecordDTO;
import com.data.woodpecker.dto.QualityRunRecordParam;
import com.data.woodpecker.entity.QualityRunRecord;
import com.data.woodpecker.mapper.QualityRunRecordMapper;
import com.data.woodpecker.mapper.QualityTableConfigMapper;
import com.data.woodpecker.utils.ContextHolder;
import com.data.woodpecker.vo.DashboardVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 质量运行记录服务（本期只读查询 + 大盘聚合；写入由后续执行器接入）。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class QualityRunRecordService {

    /** 校验状态 -> 展示标签 */
    private static final Map<String, String> STATUS_LABEL = new LinkedHashMap<>();
    /** 校验状态 -> 展示颜色 */
    private static final Map<String, String> STATUS_COLOR = new LinkedHashMap<>();

    static {
        STATUS_LABEL.put("pass", "通过");
        STATUS_LABEL.put("strong-red", "强规则红色异常");
        STATUS_LABEL.put("strong-orange", "强规则橙色异常");
        STATUS_LABEL.put("weak-red", "弱规则红色异常");
        STATUS_LABEL.put("weak-orange", "弱规则橙色异常");
        STATUS_LABEL.put("fail", "校验失败");
        STATUS_COLOR.put("pass", "#67C23A");
        STATUS_COLOR.put("strong-red", "#F56C6C");
        STATUS_COLOR.put("strong-orange", "#E6A23C");
        STATUS_COLOR.put("weak-red", "#F89D9D");
        STATUS_COLOR.put("weak-orange", "#F3C777");
        STATUS_COLOR.put("fail", "#909399");
    }

    private final QualityRunRecordMapper qualityRunRecordMapper;
    private final QualityTableConfigMapper qualityTableConfigMapper;

    public List<QualityRunRecordDTO> list(QualityRunRecordParam param) {
        List<QualityRunRecord> list = qualityRunRecordMapper.selectByParams(ContextHolder.getWorkspaceId(), param);
        return QualityRunRecordConverter.do2dtoList(list);
    }

    /**
     * 构建质量大盘聚合数据。
     */
    public DashboardVO dashboard() {
        Long ws = ContextHolder.getWorkspaceId();
        DashboardVO vo = new DashboardVO();

        // 维度通过率
        List<DashboardVO.DimensionPassRate> dimensions = new ArrayList<>();
        int passedSum = 0;
        int totalSum = 0;
        for (Map<String, Object> row : qualityRunRecordMapper.aggregateByDimension(ws)) {
            DashboardVO.DimensionPassRate d = new DashboardVO.DimensionPassRate();
            d.setDimension(str(row.get("dimension")));
            int passed = num(row.get("passed"));
            int total = num(row.get("total"));
            d.setPassed(passed);
            d.setTotal(total);
            passedSum += passed;
            totalSum += total;
            dimensions.add(d);
        }
        vo.setDimensions(dimensions);
        vo.setDimensionPassRate(totalSum == 0 ? 1.0 : (double) passedSum / totalSum);

        // 状态分布
        Map<String, Integer> statusCount = new LinkedHashMap<>();
        int statusTotal = 0;
        for (Map<String, Object> row : qualityRunRecordMapper.aggregateByCheckStatus(ws)) {
            int v = num(row.get("value"));
            statusCount.put(str(row.get("checkStatus")), v);
            statusTotal += v;
        }
        List<DashboardVO.StatusSlice> distribution = new ArrayList<>();
        for (Map.Entry<String, String> e : STATUS_LABEL.entrySet()) {
            DashboardVO.StatusSlice slice = new DashboardVO.StatusSlice();
            slice.setKey(e.getKey());
            slice.setLabel(e.getValue());
            slice.setColor(STATUS_COLOR.get(e.getKey()));
            slice.setValue(statusCount.getOrDefault(e.getKey(), 0));
            distribution.add(slice);
        }
        vo.setStatusDistribution(distribution);
        vo.setStatusTotal(statusTotal);

        // 关注项
        DashboardVO.Focus focus = new DashboardVO.Focus();
        focus.setConfiguredTableCount(qualityTableConfigMapper.countByWorkspace(ws));
        focus.setProblemTableCount(qualityRunRecordMapper.countProblemTables(ws));
        focus.setStrongProblemTableCount(
                statusCount.getOrDefault("strong-red", 0) + statusCount.getOrDefault("strong-orange", 0));
        focus.setWeakProblemTableCount(
                statusCount.getOrDefault("weak-red", 0) + statusCount.getOrDefault("weak-orange", 0));
        vo.setFocus(focus);

        // 趋势（当日 0-23 点）
        Map<Integer, Integer> hourCount = new LinkedHashMap<>();
        for (Map<String, Object> row : qualityRunRecordMapper.aggregateByHour(ws)) {
            hourCount.put(num(row.get("hour")), num(row.get("value")));
        }
        List<DashboardVO.TrendPoint> trend = new ArrayList<>();
        for (int h = 0; h < 24; h++) {
            DashboardVO.TrendPoint p = new DashboardVO.TrendPoint();
            p.setLabel(h + ":00");
            p.setValue(hourCount.getOrDefault(h, 0));
            trend.add(p);
        }
        vo.setTrend(trend);

        // TOP 问题表
        List<DashboardVO.TopProblemTable> tables = new ArrayList<>();
        for (Map<String, Object> row : qualityRunRecordMapper.topProblemTables(ws)) {
            DashboardVO.TopProblemTable t = new DashboardVO.TopProblemTable();
            t.setTable(str(row.get("table")));
            t.setProject(str(row.get("project")));
            t.setProblemRuleCount(num(row.get("problemRuleCount")));
            t.setStrongRed(num(row.get("strongRed")));
            t.setStrongOrange(num(row.get("strongOrange")));
            tables.add(t);
        }
        vo.setTopProblemTables(tables);

        // TOP 问题负责人
        List<DashboardVO.TopProblemOwner> owners = new ArrayList<>();
        int rank = 1;
        for (Map<String, Object> row : qualityRunRecordMapper.topProblemOwners(ws)) {
            DashboardVO.TopProblemOwner o = new DashboardVO.TopProblemOwner();
            o.setRank(rank++);
            o.setOwner(str(row.get("owner")));
            o.setProblemRuleCount(num(row.get("problemRuleCount")));
            o.setBlockedRuleCount(num(row.get("blockedRuleCount")));
            o.setCheckedRuleCount(num(row.get("checkedRuleCount")));
            o.setProblemTableCount(num(row.get("problemTableCount")));
            owners.add(o);
        }
        vo.setTopProblemOwners(owners);
        return vo;
    }

    private static String str(Object o) {
        return o == null ? null : String.valueOf(o);
    }

    private static int num(Object o) {
        if (o == null) {
            return 0;
        }
        if (o instanceof Number) {
            return ((Number) o).intValue();
        }
        try {
            return Integer.parseInt(String.valueOf(o));
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
