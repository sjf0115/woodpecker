package com.data.woodpecker.mapper;

import com.data.woodpecker.entity.DataCompareExecution;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface DataCompareExecutionMapper {

    @Insert("INSERT INTO data_compare_execution (task_id, status) VALUES (#{taskId}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(DataCompareExecution execution);

    @Select("SELECT * FROM data_compare_execution WHERE id = #{id}")
    DataCompareExecution findById(@Param("id") Long id);

    @Select("SELECT * FROM data_compare_execution WHERE task_id = #{taskId} ORDER BY created_at DESC")
    List<DataCompareExecution> findByTaskId(@Param("taskId") Long taskId);

    @Select("SELECT e.* FROM data_compare_execution e " +
            "INNER JOIN data_compare_task t ON e.task_id = t.id " +
            "WHERE t.workspace_id = #{workspaceId} " +
            "ORDER BY e.created_at DESC LIMIT #{limit}")
    List<DataCompareExecution> findLatest(@Param("workspaceId") Long workspaceId, @Param("limit") int limit);

    @Update("UPDATE data_compare_execution SET status = #{status}, started_at = #{startedAt} WHERE id = #{id}")
    int updateStart(@Param("id") Long id, @Param("status") String status,
                    @Param("startedAt") java.time.LocalDateTime startedAt);

    @Update("UPDATE data_compare_execution SET status = #{status}, error_msg = #{errorMsg}, " +
            "summary_json = #{summaryJson}, detail_json = #{detailJson}, compare_sql = #{compareSql}, " +
            "finished_at = #{finishedAt} WHERE id = #{id}")
    int updateFinish(@Param("id") Long id, @Param("status") String status,
                     @Param("errorMsg") String errorMsg, @Param("summaryJson") String summaryJson,
                     @Param("detailJson") String detailJson, @Param("compareSql") String compareSql,
                     @Param("finishedAt") java.time.LocalDateTime finishedAt);
}

