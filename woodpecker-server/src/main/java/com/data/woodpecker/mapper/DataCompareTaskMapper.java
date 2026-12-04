package com.data.woodpecker.mapper;

import com.data.woodpecker.entity.DataCompareTask;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface DataCompareTaskMapper {

    @Insert("INSERT INTO data_compare_task (name, mode, config_json, status, creator) " +
            "VALUES (#{name}, #{mode}, #{configJson}, #{status}, #{creator})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(DataCompareTask task);

    @Select("SELECT * FROM data_compare_task ORDER BY created_at DESC")
    List<DataCompareTask> findAll();

    @Select("SELECT * FROM data_compare_task WHERE id = #{id}")
    DataCompareTask findById(@Param("id") Long id);

    @Update("UPDATE data_compare_task SET status = #{status} WHERE id = #{id}")
    int updateStatus(@Param("id") Long id, @Param("status") String status);
}
