package com.data.woodpecker.converter;

import com.data.woodpecker.dto.QualityTableConfigDTO;
import com.data.woodpecker.dto.QualityTableConfigRequest;
import com.data.woodpecker.entity.QualityTableConfig;
import com.data.woodpecker.vo.QualityTableConfigVO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.Collections;
import java.util.List;

/**
 * 按表质量配置转换器（MapStruct）。
 */
public class QualityTableConfigConverter {

    private QualityTableConfigConverter() {
    }

    public static QualityTableConfigDTO do2dto(QualityTableConfig config) {
        return config == null ? null : Do2DtoMapper.INSTANCE.convert(config);
    }

    public static List<QualityTableConfigDTO> do2dtoList(List<QualityTableConfig> list) {
        return list == null || list.isEmpty() ? Collections.emptyList() : Do2DtoMapper.INSTANCE.convertList(list);
    }

    public static QualityTableConfigVO dto2vo(QualityTableConfigDTO dto) {
        return dto == null ? null : Dto2VoMapper.INSTANCE.convert(dto);
    }

    public static List<QualityTableConfigVO> dto2voList(List<QualityTableConfigDTO> list) {
        return list == null || list.isEmpty() ? Collections.emptyList() : Dto2VoMapper.INSTANCE.convertList(list);
    }

    public static QualityTableConfig request2do(QualityTableConfigRequest request) {
        return request == null ? null : Request2DoMapper.INSTANCE.convert(request);
    }

    @Mapper
    public interface Do2DtoMapper extends BaseConverter<QualityTableConfig, QualityTableConfigDTO> {
        Do2DtoMapper INSTANCE = Mappers.getMapper(Do2DtoMapper.class);
    }

    @Mapper
    public interface Dto2VoMapper extends BaseConverter<QualityTableConfigDTO, QualityTableConfigVO> {
        Dto2VoMapper INSTANCE = Mappers.getMapper(Dto2VoMapper.class);
    }

    @Mapper
    public interface Request2DoMapper extends BaseConverter<QualityTableConfigRequest, QualityTableConfig> {
        Request2DoMapper INSTANCE = Mappers.getMapper(Request2DoMapper.class);
    }
}
