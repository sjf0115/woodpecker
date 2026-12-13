package com.data.woodpecker.mapper;

import com.data.woodpecker.dto.QualityRunRecordParam;
import com.data.woodpecker.entity.QualityRunRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 质量运行记录 DAO（MyBatis XML Mapper，映射文件：resources/mapper/QualityRunRecordMapper.xml）。
 * 本期只读查询 + 大盘聚合；写入由后续执行器接入。
 */
@Mapper
public interface QualityRunRecordMapper {

    // 条件查询列表（按 workspace 隔离）
    List<QualityRunRecord> selectByParams(@Param("workspaceId") Long workspaceId,
                                          @Param("p") QualityRunRecordParam param);

    // 主键查询
    QualityRunRecord findById(@Param("id") Long id);

    // ===== 大盘聚合查询（返回 Map 列表，由 Service 组装 DashboardVO）=====

    // 按维度统计通过/总数：dimension, passed, total
    List<Map<String, Object>> aggregateByDimension(@Param("workspaceId") Long workspaceId);

    // 按校验状态统计：checkStatus, value
    List<Map<String, Object>> aggregateByCheckStatus(@Param("workspaceId") Long workspaceId);

    // 按小时统计运行量趋势：hour, value
    List<Map<String, Object>> aggregateByHour(@Param("workspaceId") Long workspaceId);

    // TOP 问题表：table, project, problemRuleCount, strongRed, strongOrange
    List<Map<String, Object>> topProblemTables(@Param("workspaceId") Long workspaceId);

    // TOP 问题负责人：owner, problemRuleCount, blockedRuleCount, checkedRuleCount, problemTableCount
    List<Map<String, Object>> topProblemOwners(@Param("workspaceId") Long workspaceId);

    // 问题表总数（distinct table）
    int countProblemTables(@Param("workspaceId") Long workspaceId);
}
