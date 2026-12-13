package com.data.woodpecker.mapper;

import com.data.woodpecker.dto.QualityTableConfigParam;
import com.data.woodpecker.entity.QualityTableConfig;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 按表质量配置 DAO（MyBatis XML Mapper，映射文件：resources/mapper/QualityTableConfigMapper.xml）。
 */
@Mapper
public interface QualityTableConfigMapper {

    // 条件查询列表（按 workspace 隔离）
    List<QualityTableConfig> selectByParams(@Param("workspaceId") Long workspaceId,
                                            @Param("p") QualityTableConfigParam param);

    // 主键查询
    QualityTableConfig findById(@Param("id") Long id);

    // 选择性插入
    int insertSelective(QualityTableConfig config);

    // 主键选择性更新
    int updateByIdSelective(QualityTableConfig config);

    // 主键删除
    int deleteById(@Param("id") Long id);

    // 已配置表总数（大盘 focus.configuredTableCount）
    int countByWorkspace(@Param("workspaceId") Long workspaceId);

    // 按负责人维度聚合问题表数（大盘 TOP 负责人辅助）
    List<Map<String, Object>> selectOwnerTableCount(@Param("workspaceId") Long workspaceId);
}
