package com.data.woodpecker.converter;

import com.data.woodpecker.dto.QualityMonitorDTO;
import com.data.woodpecker.dto.QualityMonitorRequest;
import com.data.woodpecker.entity.QualityMonitor;
import com.data.woodpecker.vo.QualityMonitorVO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.Collections;
import java.util.List;

/**
 * 质量监控任务转换器（MapStruct，tags 经 QualityTagMapping 互转）。
 */
public class QualityMonitorConverter {

    private QualityMonitorConverter() {
    }

    public static QualityMonitorDTO do2dto(QualityMonitor monitor) {
        return monitor == null ? null : Do2DtoMapper.INSTANCE.convert(monitor);
    }

    public static List<QualityMonitorDTO> do2dtoList(List<QualityMonitor> list) {
        return list == null || list.isEmpty() ? Collections.emptyList() : Do2DtoMapper.INSTANCE.convertList(list);
    }

    public static QualityMonitorVO dto2vo(QualityMonitorDTO dto) {
        return dto == null ? null : Dto2VoMapper.INSTANCE.convert(dto);
    }

    public static List<QualityMonitorVO> dto2voList(List<QualityMonitorDTO> list) {
        return list == null || list.isEmpty() ? Collections.emptyList() : Dto2VoMapper.INSTANCE.convertList(list);
    }

    public static QualityMonitor request2do(QualityMonitorRequest request) {
        return request == null ? null : Request2DoMapper.INSTANCE.convert(request);
    }

    @Mapper
    public interface Do2DtoMapper extends BaseConverter<QualityMonitor, QualityMonitorDTO>, QualityTagMapping {
        Do2DtoMapper INSTANCE = Mappers.getMapper(Do2DtoMapper.class);
    }

    @Mapper
    public interface Dto2VoMapper extends BaseConverter<QualityMonitorDTO, QualityMonitorVO> {
        Dto2VoMapper INSTANCE = Mappers.getMapper(Dto2VoMapper.class);
    }

    @Mapper
    public interface Request2DoMapper extends BaseConverter<QualityMonitorRequest, QualityMonitor>, QualityTagMapping {
        Request2DoMapper INSTANCE = Mappers.getMapper(Request2DoMapper.class);
    }
}
