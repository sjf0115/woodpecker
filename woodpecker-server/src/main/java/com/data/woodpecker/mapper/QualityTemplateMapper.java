package com.data.woodpecker.mapper;

import com.data.woodpecker.dto.QualityTemplateParam;
import com.data.woodpecker.entity.QualityTemplate;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 质量规则模板 DAO（MyBatis XML Mapper，映射文件：resources/mapper/QualityTemplateMapper.xml）。
 */
@Mapper
public interface QualityTemplateMapper {

    // 条件查询列表（按 workspace 隔离）
    List<QualityTemplate> selectByParams(@Param("workspaceId") Long workspaceId,
                                         @Param("p") QualityTemplateParam param);

    // 主键查询
    QualityTemplate findById(@Param("id") Long id);

    // 选择性插入
    int insertSelective(QualityTemplate template);

    // 主键选择性更新
    int updateByIdSelective(QualityTemplate template);

    // 主键删除
    int deleteById(@Param("id") Long id);
}
