package com.data.woodpecker.converter;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * 质量模块 tags 转换基接口（MapStruct 会自动选用下述类型匹配的默认方法完成
 * DO 侧 JSON 字符串 与 DTO/VO 侧 List&lt;String&gt; 的互转）。
 */
public interface QualityTagMapping {

    Gson QUALITY_GSON = new Gson();

    default String tagsToJson(List<String> tags) {
        if (tags == null || tags.isEmpty()) {
            return null;
        }
        return QUALITY_GSON.toJson(tags);
    }

    default List<String> jsonToTags(String json) {
        if (StringUtils.isBlank(json)) {
            return new ArrayList<>();
        }
        try {
            List<String> list = QUALITY_GSON.fromJson(json, new TypeToken<List<String>>() {}.getType());
            return list == null ? new ArrayList<>() : list;
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }
}
