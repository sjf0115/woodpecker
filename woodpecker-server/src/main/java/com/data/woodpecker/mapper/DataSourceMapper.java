package com.data.woodpecker.mapper;

import com.data.woodpecker.entity.DataSource;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 数据源 DAO（MyBatis XML Mapper，映射文件：resources/mapper/DataSourceMapper.xml）。
 */
@Mapper
public interface DataSourceMapper {

    // 根据业务ID查询
    DataSource selectByDatasourceId(String datasourceId);

    // 根据名称查询（用于重名校验，按 workspace 隔离）
    List<DataSource> selectByDatasourceName(@Param("datasourceName") String datasourceName,
                                            @Param("workspaceId") Long workspaceId);

    // 根据条件查询列表
    List<DataSource> selectByParams(DataSource datasource);

    // 选择性插入
    int insertSelective(DataSource dataSource);

    // 根据业务ID选择性更新
    int updateByDataSourceIdSelective(DataSource dataSource);

    // 根据业务ID删除
    int deleteByDatasourceId(String datasourceId);
}
