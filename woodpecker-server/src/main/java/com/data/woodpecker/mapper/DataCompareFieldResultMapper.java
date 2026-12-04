package com.data.woodpecker.mapper;

import com.data.woodpecker.entity.DataCompareFieldResult;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface DataCompareFieldResultMapper {

    @Insert("INSERT INTO data_compare_field_result (execution_id, source_field, target_field, " +
            "diff_type, matched_rows, mismatched_rows, diff_ratio, pass) " +
            "VALUES (#{executionId}, #{sourceField}, #{targetField}, " +
            "#{diffType}, #{matchedRows}, #{mismatchedRows}, #{diffRatio}, #{pass})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(DataCompareFieldResult result);

    @Select("SELECT * FROM data_compare_field_result WHERE execution_id = #{executionId} ORDER BY id")
    List<DataCompareFieldResult> findByExecutionId(@Param("executionId") Long executionId);

    @Delete("DELETE FROM data_compare_field_result WHERE execution_id = #{executionId}")
    int deleteByExecutionId(@Param("executionId") Long executionId);
}

