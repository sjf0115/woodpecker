package com.data.woodpecker.mapper;

import com.data.woodpecker.entity.NotificationReceiver;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 通知接收器 Mapper（纯注解式 MyBatis）。按 workspace 隔离，绑定 sender_id。
 * 分页用 (#{senderId} IS NULL OR sender_id = #{senderId}) 技巧实现可选过滤。
 */
@Mapper
public interface NotificationReceiverMapper {

    @Select("SELECT * FROM tb_notification_receiver WHERE id = #{id}")
    NotificationReceiver selectById(@Param("id") Long id);

    @Insert("INSERT INTO tb_notification_receiver (workspace_id, sender_id, type, config, create_by, create_time, update_by, update_time) " +
            "VALUES (#{workspaceId}, #{senderId}, #{type}, #{config}, #{createBy}, #{createTime}, #{updateBy}, #{updateTime})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(NotificationReceiver receiver);

    @Update("UPDATE tb_notification_receiver SET sender_id = #{senderId}, type = #{type}, config = #{config}, " +
            "update_by = #{updateBy}, update_time = #{updateTime} WHERE id = #{id}")
    int updateById(NotificationReceiver receiver);

    @Delete("DELETE FROM tb_notification_receiver WHERE id = #{id}")
    int deleteById(@Param("id") Long id);

    @Delete("DELETE FROM tb_notification_receiver WHERE sender_id = #{senderId}")
    int deleteBySenderId(@Param("senderId") Long senderId);

    @Select("SELECT * FROM tb_notification_receiver WHERE workspace_id = #{workspaceId} " +
            "AND (#{senderId,jdbcType=BIGINT} IS NULL OR sender_id = #{senderId,jdbcType=BIGINT}) " +
            "ORDER BY create_time DESC LIMIT #{offset}, #{pageSize}")
    List<NotificationReceiver> receiverPage(@Param("workspaceId") Long workspaceId,
                                            @Param("senderId") Long senderId,
                                            @Param("offset") int offset,
                                            @Param("pageSize") int pageSize);

    @Select("SELECT COUNT(*) FROM tb_notification_receiver WHERE workspace_id = #{workspaceId} " +
            "AND (#{senderId,jdbcType=BIGINT} IS NULL OR sender_id = #{senderId,jdbcType=BIGINT})")
    long countReceiverPage(@Param("workspaceId") Long workspaceId, @Param("senderId") Long senderId);

    @Select("SELECT * FROM tb_notification_receiver WHERE workspace_id = #{workspaceId} ORDER BY create_time DESC")
    List<NotificationReceiver> listByWorkspace(@Param("workspaceId") Long workspaceId);

    @Select("SELECT * FROM tb_notification_receiver WHERE sender_id = #{senderId}")
    List<NotificationReceiver> listBySenderId(@Param("senderId") Long senderId);
}
