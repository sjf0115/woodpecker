package com.data.woodpecker.mapper;

import com.data.woodpecker.entity.Tenant;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 租户 Mapper（纯注解式 MyBatis），按 workspace 隔离。
 */
@Mapper
public interface TenantMapper {

    @Select("SELECT * FROM tb_tenant WHERE id = #{id}")
    Tenant selectById(@Param("id") Long id);

    @Select("SELECT * FROM tb_tenant WHERE tenant = #{tenant} LIMIT 1")
    Tenant selectByTenant(@Param("tenant") String tenant);

    @Select("SELECT * FROM tb_tenant WHERE workspace_id = #{workspaceId} ORDER BY create_time DESC")
    List<Tenant> listByWorkspaceId(@Param("workspaceId") Long workspaceId);

    @Insert("INSERT INTO tb_tenant (tenant, workspace_id, create_by, create_time, update_by, update_time) " +
            "VALUES (#{tenant}, #{workspaceId}, #{createBy}, #{createTime}, #{updateBy}, #{updateTime})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Tenant tenant);

    @Update("UPDATE tb_tenant SET tenant = #{tenant}, workspace_id = #{workspaceId}, update_by = #{updateBy}, update_time = #{updateTime} WHERE id = #{id}")
    int updateById(Tenant tenant);

    @Delete("DELETE FROM tb_tenant WHERE id = #{id}")
    int deleteById(@Param("id") Long id);
}
