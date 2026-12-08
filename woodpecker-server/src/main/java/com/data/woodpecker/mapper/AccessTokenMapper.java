package com.data.woodpecker.mapper;

import com.data.woodpecker.entity.AccessToken;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 访问令牌 Mapper（纯注解式 MyBatis）。
 * 分页采用 LIMIT + COUNT 两条查询，由 Service 组装 PageResult（不引 MyBatis-Plus）。
 */
@Mapper
public interface AccessTokenMapper {

    @Select("SELECT * FROM tb_access_token WHERE token = #{token} LIMIT 1")
    AccessToken selectByToken(@Param("token") String token);

    @Select("SELECT * FROM tb_access_token WHERE id = #{id}")
    AccessToken selectById(@Param("id") Long id);

    @Insert("INSERT INTO tb_access_token (workspace_id, user_id, token, expire_time, create_by, create_time, update_by, update_time) " +
            "VALUES (#{workspaceId}, #{userId}, #{token}, #{expireTime}, #{createBy}, #{createTime}, #{updateBy}, #{updateTime})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(AccessToken accessToken);

    @Update("UPDATE tb_access_token SET workspace_id = #{workspaceId}, user_id = #{userId}, token = #{token}, " +
            "expire_time = #{expireTime}, update_by = #{updateBy}, update_time = #{updateTime} WHERE id = #{id}")
    int updateById(AccessToken accessToken);

    @Delete("DELETE FROM tb_access_token WHERE id = #{id}")
    int deleteById(@Param("id") Long id);

    @Select("SELECT * FROM tb_access_token WHERE workspace_id = #{workspaceId} AND user_id = #{userId} " +
            "ORDER BY create_time DESC LIMIT #{offset}, #{pageSize}")
    List<AccessToken> page(@Param("workspaceId") Long workspaceId,
                           @Param("userId") Long userId,
                           @Param("offset") int offset,
                           @Param("pageSize") int pageSize);

    @Select("SELECT COUNT(*) FROM tb_access_token WHERE workspace_id = #{workspaceId} AND user_id = #{userId}")
    long countPage(@Param("workspaceId") Long workspaceId, @Param("userId") Long userId);
}
