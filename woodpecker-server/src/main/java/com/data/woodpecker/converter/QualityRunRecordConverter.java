package com.data.woodpecker.converter;

import com.data.woodpecker.dto.QualityRunRecordDTO;
import com.data.woodpecker.entity.QualityRunRecord;
import com.data.woodpecker.vo.QualityRunRecordVO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.Collections;
import java.util.List;

/**
 * 质量运行记录转换器（MapStruct，只读；tags 经 QualityTagMapping 互转）。
 */
public class QualityRunRecordConverter {

    private QualityRunRecordConverter() {
    }

    public static QualityRunRecordDTO do2dto(QualityRunRecord record) {
        return record == null ? null : Do2DtoMapper.INSTANCE.convert(record);
    }

    public static List<QualityRunRecordDTO> do2dtoList(List<QualityRunRecord> list) {
        return list == null || list.isEmpty() ? Collections.emptyList() : Do2DtoMapper.INSTANCE.convertList(list);
    }

    public static QualityRunRecordVO dto2vo(QualityRunRecordDTO dto) {
        return dto == null ? null : Dto2VoMapper.INSTANCE.convert(dto);
    }

    public static List<QualityRunRecordVO> dto2voList(List<QualityRunRecordDTO> list) {
        return list == null || list.isEmpty() ? Collections.emptyList() : Dto2VoMapper.INSTANCE.convertList(list);
    }

    @Mapper
    public interface Do2DtoMapper extends BaseConverter<QualityRunRecord, QualityRunRecordDTO>, QualityTagMapping {
        Do2DtoMapper INSTANCE = Mappers.getMapper(Do2DtoMapper.class);
    }

    @Mapper
    public interface Dto2VoMapper extends BaseConverter<QualityRunRecordDTO, QualityRunRecordVO> {
        Dto2VoMapper INSTANCE = Mappers.getMapper(Dto2VoMapper.class);
    }
}
