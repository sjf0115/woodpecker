package com.data.woodpecker.runner.command;

import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 执行命令 Mapper（纯 MyBatis 注解式，迁移自 DataVines CommandMapper + CommandServiceImpl）。
 *
 * getStartCommand 保留 DataVines 的按槽位取模分片语义：
 * {@code MOD(id, totalSlot) = currentSlot}，多节点部署时各节点仅拉取属于自身槽位的命令；
 * 单节点 totalSlot=1/currentSlot=0 即拉取全部。
 */
@Mapper
public interface CommandMapper {

    @Insert("INSERT INTO command (type, parameter, execution_id, execute_host, priority) " +
            "VALUES (#{type}, #{parameter}, #{executionId}, #{executeHost}, #{priority})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Command command);

    /**
     * 拉取属于本节点槽位的一条 START 命令（对照 DataVines CommandMapper.getStartCommand）
     */
    @Select("SELECT * FROM command WHERE type = 'START' AND MOD(id, #{totalSlot}) = #{currentSlot} " +
            "ORDER BY id LIMIT 1")
    Command getStartCommand(@Param("totalSlot") int totalSlot, @Param("currentSlot") int currentSlot);

    /**
     * 拉取投递到本执行节点的 KILL 命令（对照 listKillCommandByExecuteHost）
     */
    @Select("SELECT * FROM command WHERE type = 'KILL' AND execute_host = #{executeHost} LIMIT 20")
    List<Command> listKillCommandByExecuteHost(@Param("executeHost") String executeHost);

    @Delete("DELETE FROM command WHERE id = #{id}")
    int deleteById(@Param("id") Long id);

    /**
     * 将命令标记为指定类型（调度异常时置 ERROR，对照 DataVines updateCommand）
     */
    @Update("UPDATE command SET type = #{type} WHERE id = #{id}")
    int updateType(@Param("id") Long id, @Param("type") String type);

    /**
     * 启动清理：删除对应执行已不在 PENDING/RUNNING 的遗留 START 命令
     * （遗留执行实例已由 markOrphanAsFailed 标记 FAILED，其命令不应再被拉起）
     */
    @Delete("DELETE c FROM command c " +
            "LEFT JOIN data_compare_execution e ON c.execution_id = e.id " +
            "WHERE c.type = 'START' AND (e.id IS NULL OR e.status NOT IN ('PENDING', 'RUNNING'))")
    int deleteStaleStartCommands();
}
