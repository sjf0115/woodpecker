package com.data.woodpecker.service;

import com.data.woodpecker.entity.DataCompareExecution;
import com.data.woodpecker.mapper.DataCompareExecutionMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 执行日志服务（对照 DataVines LogService）。
 *
 * 按 data_compare_execution.log_path 读取 SiftingAppender 落盘的执行日志文件，
 * 支持 offsetLine 游标增量拉取：前端运行中每 3s 携带上次返回的 offsetLine 再次请求，
 * 服务端从该行之后继续读取，返回新增内容与新的游标。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ExecutionLogService {

    /** 单次读取默认行数上限 */
    private static final int DEFAULT_LIMIT = 10000;

    private final DataCompareExecutionMapper executionMapper;

    /**
     * 增量读取执行日志。
     *
     * @param executionId 执行记录 ID
     * @param offsetLine  起始行游标（从 0 开始，返回本次读取后的新游标）
     * @param limit       本次最多读取行数（&lt;=0 时用默认值）
     * @return content-日志文本；offsetLine-下次请求应携带的游标；exists-日志文件是否已生成
     */
    public Map<String, Object> queryLog(Long executionId, int offsetLine, Integer limit) {
        DataCompareExecution execution = executionMapper.findById(executionId);
        if (execution == null) {
            throw new IllegalArgumentException("执行记录不存在: " + executionId);
        }

        Map<String, Object> result = new LinkedHashMap<>();
        int fromLine = Math.max(offsetLine, 0);
        int readLimit = (limit == null || limit <= 0) ? DEFAULT_LIMIT : limit;

        String logPath = execution.getLogPath();
        // 执行尚未 ack（PENDING）或未落盘：返回空内容与原游标，前端可继续轮询
        if (StringUtils.isBlank(logPath)) {
            result.put("content", "");
            result.put("offsetLine", fromLine);
            result.put("exists", false);
            return result;
        }

        Path path = Paths.get(logPath);
        if (!Files.exists(path)) {
            result.put("content", "");
            result.put("offsetLine", fromLine);
            result.put("exists", false);
            return result;
        }

        List<String> lines = readPartFileContent(path, fromLine, readLimit);
        StringBuilder msg = new StringBuilder();
        for (String line : lines) {
            msg.append(line).append("\n");
        }
        result.put("content", msg.toString());
        result.put("offsetLine", fromLine + lines.size());
        result.put("exists", true);
        return result;
    }

    /**
     * 从指定行开始读取至多 limit 行（对照 readPartFileContent）。
     * 文件读取异常/编码问题返回空列表，不阻断前端轮询。
     */
    private List<String> readPartFileContent(Path path, int skipLine, int limit) {
        try (Stream<String> stream = Files.lines(path, StandardCharsets.UTF_8)) {
            return stream.skip(skipLine).limit(limit).collect(Collectors.toList());
        } catch (IOException | RuntimeException e) {
            log.error("read execution log file error, path: {}", path, e);
            return Collections.emptyList();
        }
    }
}
