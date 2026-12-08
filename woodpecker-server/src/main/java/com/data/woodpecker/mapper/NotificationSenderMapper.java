package com.data.woodpecker.mapper;

import com.data.woodpecker.entity.NotificationSender;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 通知发送器 Mapper（纯注解式 MyBatis）。按 workspace 隔离。
 * 分页/搜索用 (#{searchVal} IS NULL OR ...) 技巧实现可选过滤，避免动态 script。
 */
@Mapper
public interface NotificationSenderMapper {

    @Select("SELECT * FROM tb_notification_sender WHERE id = #{id}")
    NotificationSender selectById(@Param("id") Long id);

    @Select("SELECT * FROM tb_notification_sender WHERE workspace_id = #{workspaceId} AND name = #{name} LIMIT 1")
    NotificationSender selectByWorkspaceAndName(@Param("workspaceId") Long workspaceId, @Param("name") String name);

    @Insert("INSERT INTO tb_notification_sender (workspace_id, type, name, config, create_by, create_time, update_by, update_time) " +
            "VALUES (#{workspaceId}, #{type}, #{name}, #{config}, #{createBy}, #{createTime}, #{updateBy}, #{updateTime})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(NotificationSender sender);

    @Update("UPDATE tb_notification_sender SET type = #{type}, name = #{name}, config = #{config}, " +
            "update_by = #{updateBy}, update_time = #{updateTime} WHERE id = #{id}")
    int updateById(NotificationSender sender);

    @Delete("DELETE FROM tb_notification_sender WHERE id = #{id}")
    int deleteById(@Param("id") Long id);

    @Select("SELECT * FROM tb_notification_sender WHERE workspace_id = #{workspaceId} " +
            "AND (#{searchVal,jdbcType=VARCHAR} IS NULL OR name LIKE CONCAT('%', #{searchVal,jdbcType=VARCHAR}, '%')) " +
            "ORDER BY create_time DESC LIMIT #{offset}, #{pageSize}")
    List<NotificationSender> senderPage(@Param("workspaceId") Long workspaceId,
                                        @Param("searchVal") String searchVal,
                                        @Param("offset") int offset,
                                        @Param("pageSize") int pageSize);

    @Select("SELECT COUNT(*) FROM tb_notification_sender WHERE workspace_id = #{workspaceId} " +
            "AND (#{searchVal,jdbcType=VARCHAR} IS NULL OR name LIKE CONCAT('%', #{searchVal,jdbcType=VARCHAR}, '%'))")
    long countSenderPage(@Param("workspaceId") Long workspaceId, @Param("searchVal") String searchVal);

    @Select("SELECT * FROM tb_notification_sender WHERE workspace_id = #{workspaceId} AND type = #{type} " +
            "AND (#{searchVal,jdbcType=VARCHAR} IS NULL OR name LIKE CONCAT('%', #{searchVal,jdbcType=VARCHAR}, '%')) " +
            "ORDER BY create_time DESC")
    List<NotificationSender> listByWorkspaceAndType(@Param("workspaceId") Long workspaceId,
                                                    @Param("type") String type,
                                                    @Param("searchVal") String searchVal);

    @Select("SELECT * FROM tb_notification_sender WHERE workspace_id = #{workspaceId} ORDER BY create_time DESC")
    List<NotificationSender> listByWorkspace(@Param("workspaceId") Long workspaceId);
}
