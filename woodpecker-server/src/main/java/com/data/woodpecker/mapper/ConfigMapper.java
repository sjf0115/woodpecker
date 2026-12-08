package com.data.woodpecker.mapper;

import com.data.woodpecker.entity.Config;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 配置 Mapper（纯注解式 MyBatis）。
 * 分页/搜索用 (#{searchVal} IS NULL OR ...) 技巧实现可选过滤，避免动态 script。
 */
@Mapper
public interface ConfigMapper {

    @Select("SELECT * FROM tb_config WHERE id = #{id}")
    Config selectById(@Param("id") Long id);

    @Select("SELECT * FROM tb_config WHERE var_key = #{varKey} LIMIT 1")
    Config selectByVarKey(@Param("varKey") String varKey);

    @Insert("INSERT INTO tb_config (workspace_id, var_key, var_value, is_default, create_by, create_time, update_by, update_time) " +
            "VALUES (#{workspaceId}, #{varKey}, #{varValue}, #{isDefault}, #{createBy}, #{createTime}, #{updateBy}, #{updateTime})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Config config);

    @Update("UPDATE tb_config SET var_key = #{varKey}, var_value = #{varValue}, is_default = #{isDefault}, " +
            "update_by = #{updateBy}, update_time = #{updateTime} WHERE id = #{id}")
    int updateById(Config config);

    @Delete("DELETE FROM tb_config WHERE id = #{id}")
    int deleteById(@Param("id") Long id);

    @Select("SELECT * FROM tb_config WHERE workspace_id = #{workspaceId} " +
            "AND (#{searchVal,jdbcType=VARCHAR} IS NULL OR var_key LIKE CONCAT('%', #{searchVal,jdbcType=VARCHAR}, '%')) " +
            "ORDER BY create_time DESC LIMIT #{offset}, #{pageSize}")
    List<Config> configPage(@Param("workspaceId") Long workspaceId,
                            @Param("searchVal") String searchVal,
                            @Param("offset") int offset,
                            @Param("pageSize") int pageSize);

    @Select("SELECT COUNT(*) FROM tb_config WHERE workspace_id = #{workspaceId} " +
            "AND (#{searchVal,jdbcType=VARCHAR} IS NULL OR var_key LIKE CONCAT('%', #{searchVal,jdbcType=VARCHAR}, '%'))")
    long countConfigPage(@Param("workspaceId") Long workspaceId, @Param("searchVal") String searchVal);
}
