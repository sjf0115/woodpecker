package com.data.woodpecker.mapper;

import com.data.woodpecker.dto.QualityMonitorParam;
import com.data.woodpecker.entity.QualityMonitor;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 质量监控任务 DAO（MyBatis XML Mapper，映射文件：resources/mapper/QualityMonitorMapper.xml）。
 */
@Mapper
public interface QualityMonitorMapper {

    // 条件查询列表（按 workspace 隔离）
    List<QualityMonitor> selectByParams(@Param("workspaceId") Long workspaceId,
                                        @Param("p") QualityMonitorParam param);

    // 主键查询
    QualityMonitor findById(@Param("id") Long id);

    // 选择性插入
    int insertSelective(QualityMonitor monitor);

    // 主键选择性更新
    int updateByIdSelective(QualityMonitor monitor);

    // 主键删除
    int deleteById(@Param("id") Long id);
}
