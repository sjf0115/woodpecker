package com.data.woodpecker.mapper;

import com.data.woodpecker.dto.QualityRuleParam;
import com.data.woodpecker.entity.QualityRule;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 质量规则 DAO（MyBatis XML Mapper，映射文件：resources/mapper/QualityRuleMapper.xml）。
 */
@Mapper
public interface QualityRuleMapper {

    // 条件查询列表（按 workspace 隔离）
    List<QualityRule> selectByParams(@Param("workspaceId") Long workspaceId,
                                     @Param("p") QualityRuleParam param);

    // 主键查询
    QualityRule findById(@Param("id") Long id);

    // 选择性插入
    int insertSelective(QualityRule rule);

    // 主键选择性更新
    int updateByIdSelective(QualityRule rule);

    // 主键删除
    int deleteById(@Param("id") Long id);

    // 按模板ID统计规则数（用于模板库 ruleCount 实时统计）
    int countByTemplateId(@Param("workspaceId") Long workspaceId, @Param("templateId") Long templateId);

    // 按目标表统计启用规则数（用于大盘/表配置）
    int countEnabledByTable(@Param("workspaceId") Long workspaceId, @Param("table") String table);

    // 按模板ID统计已应用（去重）目标表数（用于按模板应用视图）
    int countDistinctTableByTemplateId(@Param("workspaceId") Long workspaceId, @Param("templateId") Long templateId);
}
