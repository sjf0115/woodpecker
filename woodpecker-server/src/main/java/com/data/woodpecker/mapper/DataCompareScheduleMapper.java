package com.data.woodpecker.mapper;

import com.data.woodpecker.entity.DataCompareSchedule;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 定时调度 Mapper（纯 MyBatis 注解式，对照 DataVines JobScheduleMapper）。
 *
 * findAll 联表 data_compare_task 填充 taskName/taskMode（transient 字段），供列表展示。
 */
@Mapper
public interface DataCompareScheduleMapper {

    @Insert("INSERT INTO data_compare_schedule (workspace_id, task_id, cron_expression, status, " +
            "start_time, end_time, creator) " +
            "VALUES (#{workspaceId}, #{taskId}, #{cronExpression}, #{status}, " +
            "#{startTime}, #{endTime}, #{creator})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(DataCompareSchedule schedule);

    @Select("SELECT * FROM data_compare_schedule WHERE id = #{id}")
    DataCompareSchedule findById(@Param("id") Long id);

    @Select("SELECT * FROM data_compare_schedule WHERE task_id = #{taskId} LIMIT 1")
    DataCompareSchedule findByTaskId(@Param("taskId") Long taskId);

    @Select("SELECT s.*, t.name AS task_name, t.mode AS task_mode " +
            "FROM data_compare_schedule s " +
            "LEFT JOIN data_compare_task t ON s.task_id = t.id " +
            "WHERE s.workspace_id = #{workspaceId} ORDER BY s.create_time DESC")
    List<DataCompareSchedule> findAllByWorkspace(@Param("workspaceId") Long workspaceId);

    @Select("SELECT * FROM data_compare_schedule WHERE status = 1")
    List<DataCompareSchedule> findAllEnabled();

    @Update("UPDATE data_compare_schedule SET cron_expression = #{cronExpression}, " +
            "start_time = #{startTime}, end_time = #{endTime} WHERE id = #{id}")
    int update(DataCompareSchedule schedule);

    @Update("UPDATE data_compare_schedule SET status = #{status} WHERE id = #{id}")
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    @Delete("DELETE FROM data_compare_schedule WHERE id = #{id}")
    int deleteById(@Param("id") Long id);
}
