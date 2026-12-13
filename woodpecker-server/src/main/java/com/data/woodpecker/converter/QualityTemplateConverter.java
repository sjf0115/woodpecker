package com.data.woodpecker.converter;

import com.data.woodpecker.dto.QualityTemplateDTO;
import com.data.woodpecker.dto.QualityTemplateRequest;
import com.data.woodpecker.entity.QualityTemplate;
import com.data.woodpecker.vo.QualityTemplateVO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.Collections;
import java.util.List;

/**
 * 质量规则模板转换器（MapStruct，画像平台风格）。
 */
public class QualityTemplateConverter {

    private QualityTemplateConverter() {
    }

    public static QualityTemplateDTO do2dto(QualityTemplate template) {
        return template == null ? null : Do2DtoMapper.INSTANCE.convert(template);
    }

    public static List<QualityTemplateDTO> do2dtoList(List<QualityTemplate> list) {
        return list == null || list.isEmpty() ? Collections.emptyList() : Do2DtoMapper.INSTANCE.convertList(list);
    }

    public static QualityTemplateVO dto2vo(QualityTemplateDTO dto) {
        return dto == null ? null : Dto2VoMapper.INSTANCE.convert(dto);
    }

    public static List<QualityTemplateVO> dto2voList(List<QualityTemplateDTO> list) {
        return list == null || list.isEmpty() ? Collections.emptyList() : Dto2VoMapper.INSTANCE.convertList(list);
    }

    public static QualityTemplate request2do(QualityTemplateRequest request) {
        return request == null ? null : Request2DoMapper.INSTANCE.convert(request);
    }

    @Mapper
    public interface Do2DtoMapper extends BaseConverter<QualityTemplate, QualityTemplateDTO> {
        Do2DtoMapper INSTANCE = Mappers.getMapper(Do2DtoMapper.class);
    }

    @Mapper
    public interface Dto2VoMapper extends BaseConverter<QualityTemplateDTO, QualityTemplateVO> {
        Dto2VoMapper INSTANCE = Mappers.getMapper(Dto2VoMapper.class);
    }

    @Mapper
    public interface Request2DoMapper extends BaseConverter<QualityTemplateRequest, QualityTemplate> {
        Request2DoMapper INSTANCE = Mappers.getMapper(Request2DoMapper.class);
    }
}
