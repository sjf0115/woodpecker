package com.data.woodpecker.mapper;

import com.data.woodpecker.entity.WorkSpace;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

/**
 * 工作空间 Mapper（纯注解式 MyBatis）。
 * 依赖 map-underscore-to-camel-case 自动映射 create_by -> createBy 等。
 */
@Mapper
public interface WorkSpaceMapper {

    @Select("SELECT * FROM tb_workspace WHERE id = #{id}")
    WorkSpace selectById(@Param("id") Long id);

    @Select("SELECT * FROM tb_workspace WHERE name = #{name} LIMIT 1")
    WorkSpace selectByName(@Param("name") String name);

    @Insert("INSERT INTO tb_workspace (name, create_by, create_time, update_by, update_time) " +
            "VALUES (#{name}, #{createBy}, #{createTime}, #{updateBy}, #{updateTime})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(WorkSpace workSpace);

    @Update("UPDATE tb_workspace SET name = #{name}, update_by = #{updateBy}, update_time = #{updateTime} WHERE id = #{id}")
    int updateById(WorkSpace workSpace);

    @Delete("DELETE FROM tb_workspace WHERE id = #{id}")
    int deleteById(@Param("id") Long id);
}
