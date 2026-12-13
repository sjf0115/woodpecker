package com.data.woodpecker.converter;

import com.data.woodpecker.dto.QualityRuleDTO;
import com.data.woodpecker.dto.QualityRuleRequest;
import com.data.woodpecker.entity.QualityRule;
import com.data.woodpecker.vo.QualityRuleVO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.Collections;
import java.util.List;

/**
 * 质量规则转换器（MapStruct）。
 * tags：DO 侧 JSON 字符串 ↔ DTO/VO 侧 List&lt;String&gt;，由 QualityTagMapping 默认方法完成。
 */
public class QualityRuleConverter {

    private QualityRuleConverter() {
    }

    public static QualityRuleDTO do2dto(QualityRule rule) {
        return rule == null ? null : Do2DtoMapper.INSTANCE.convert(rule);
    }

    public static List<QualityRuleDTO> do2dtoList(List<QualityRule> list) {
        return list == null || list.isEmpty() ? Collections.emptyList() : Do2DtoMapper.INSTANCE.convertList(list);
    }

    public static QualityRuleVO dto2vo(QualityRuleDTO dto) {
        return dto == null ? null : Dto2VoMapper.INSTANCE.convert(dto);
    }

    public static List<QualityRuleVO> dto2voList(List<QualityRuleDTO> list) {
        return list == null || list.isEmpty() ? Collections.emptyList() : Dto2VoMapper.INSTANCE.convertList(list);
    }

    public static QualityRule request2do(QualityRuleRequest request) {
        return request == null ? null : Request2DoMapper.INSTANCE.convert(request);
    }

    @Mapper
    public interface Do2DtoMapper extends BaseConverter<QualityRule, QualityRuleDTO>, QualityTagMapping {
        Do2DtoMapper INSTANCE = Mappers.getMapper(Do2DtoMapper.class);
    }

    @Mapper
    public interface Dto2VoMapper extends BaseConverter<QualityRuleDTO, QualityRuleVO> {
        Dto2VoMapper INSTANCE = Mappers.getMapper(Dto2VoMapper.class);
    }

    @Mapper
    public interface Request2DoMapper extends BaseConverter<QualityRuleRequest, QualityRule>, QualityTagMapping {
        Request2DoMapper INSTANCE = Mappers.getMapper(Request2DoMapper.class);
    }
}
