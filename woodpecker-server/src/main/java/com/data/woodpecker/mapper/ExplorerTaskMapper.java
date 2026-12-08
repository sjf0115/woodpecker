package com.data.woodpecker.mapper;

import com.data.woodpecker.entity.ExplorerTask;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface ExplorerTaskMapper {
    
    @Insert("INSERT INTO explorer_task (workspace_id, task_name, data_source_id, database_name, table_name, " +
            "field_explorer, sample_rate, parallelism, status, message) " +
            "VALUES (#{workspaceId}, #{taskName}, #{dataSourceId}, #{databaseName}, #{tableName}, " +
            "#{fieldExplorer}, #{sampleRate}, #{parallelism}, #{status}, #{message})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(ExplorerTask task);
    
    @Select("SELECT * FROM explorer_task WHERE workspace_id = #{workspaceId} ORDER BY created_at DESC")
    List<ExplorerTask> findAll(@Param("workspaceId") Long workspaceId);
}
