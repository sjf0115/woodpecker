package com.data.woodpecker.mapper;

import com.data.woodpecker.entity.DataCompareTask;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface DataCompareTaskMapper {

    @Insert("INSERT INTO data_compare_task (workspace_id, name, mode, config_json, status, creator) " +
            "VALUES (#{workspaceId}, #{name}, #{mode}, #{configJson}, #{status}, #{creator})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(DataCompareTask task);

    @Select("SELECT * FROM data_compare_task WHERE workspace_id = #{workspaceId} ORDER BY created_at DESC")
    List<DataCompareTask> findAll(@Param("workspaceId") Long workspaceId);

    @Select("SELECT * FROM data_compare_task WHERE id = #{id}")
    DataCompareTask findById(@Param("id") Long id);

    @Update("UPDATE data_compare_task SET status = #{status} WHERE id = #{id}")
    int updateStatus(@Param("id") Long id, @Param("status") String status);

    /** 启动清理：遗留 RUNNING 任务标记 FAILED（与 markOrphanAsFailed 配套） */
    @Update("UPDATE data_compare_task SET status = 'FAILED' WHERE status = 'RUNNING'")
    int markRunningAsFailed();
}
