package com.data.woodpecker.mapper;

import com.data.woodpecker.entity.DataCompareExecution;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface DataCompareExecutionMapper {

    @Insert("INSERT INTO data_compare_execution (task_id, status, trigger_type, schedule_time, retry_times, timeout) " +
            "VALUES (#{taskId}, #{status}, #{triggerType}, #{scheduleTime}, " +
            "COALESCE(#{retryTimes}, 0), COALESCE(#{timeout}, 3600))")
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

    /** 执行认领(ack)：回写开始时间/日志路径/执行节点/状态(对照 DataVines JobExecuteManager.doAck) */
    @Update("UPDATE data_compare_execution SET status = #{status}, started_at = #{startedAt}, " +
            "log_path = #{logPath}, execute_host = #{executeHost} WHERE id = #{id}")
    int updateAck(@Param("id") Long id, @Param("status") String status,
                  @Param("startedAt") java.time.LocalDateTime startedAt,
                  @Param("logPath") String logPath, @Param("executeHost") String executeHost);

    /** 仅更新状态(终态回写/KILL/超时) */
    @Update("UPDATE data_compare_execution SET status = #{status}, finished_at = #{finishedAt} WHERE id = #{id}")
    int updateStatus(@Param("id") Long id, @Param("status") String status,
                     @Param("finishedAt") java.time.LocalDateTime finishedAt);

    /** 同任务未完结执行(并发防重：存在则拒绝新提交) */
    @Select("SELECT COUNT(*) FROM data_compare_execution WHERE task_id = #{taskId} AND status IN ('PENDING', 'RUNNING')")
    int countUnfinishedByTaskId(@Param("taskId") Long taskId);

    /** 失败重试前扣减剩余重试次数(对照 updateJobExecutionRetryTimes) */
    @Update("UPDATE data_compare_execution SET retry_times = #{retryTimes} WHERE id = #{id}")
    int updateRetryTimes(@Param("id") Long id, @Param("retryTimes") int retryTimes);

    /** 启动清理：遗留的 PENDING/RUNNING 实例标记 FAILED(单节点 failover 退化实现) */
    @Update("UPDATE data_compare_execution SET status = 'FAILED', error_msg = '服务重启，执行中断', " +
            "finished_at = NOW() WHERE status IN ('PENDING', 'RUNNING')")
    int markOrphanAsFailed();
}

