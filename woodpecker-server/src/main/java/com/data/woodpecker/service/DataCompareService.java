package com.data.woodpecker.service;

import com.data.woodpecker.dto.CompareTaskCreateRequest;
import com.data.woodpecker.entity.DataCompareExecution;
import com.data.woodpecker.entity.DataCompareFieldResult;
import com.data.woodpecker.entity.DataCompareTask;
import com.data.woodpecker.entity.User;
import com.data.woodpecker.mapper.DataCompareExecutionMapper;
import com.data.woodpecker.mapper.DataCompareFieldResultMapper;
import com.data.woodpecker.mapper.DataCompareTaskMapper;
import com.data.woodpecker.runner.command.Command;
import com.data.woodpecker.runner.command.CommandMapper;
import com.data.woodpecker.runner.command.CommandType;
import com.data.woodpecker.runner.core.ExecutionStatus;
import com.data.woodpecker.utils.ContextHolder;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.woodpecker.engine.api.entity.CompareScriptConfig;
import com.woodpecker.engine.api.entity.CompareScriptConfig.CompareSetting;
import com.woodpecker.engine.api.entity.CompareScriptConfig.CompareSide;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.sf.jsqlparser.parser.CCJSqlParserUtil;
import net.sf.jsqlparser.schema.Column;
import net.sf.jsqlparser.statement.Statement;
import net.sf.jsqlparser.statement.select.AllColumns;
import net.sf.jsqlparser.statement.select.ParenthesedSelect;
import net.sf.jsqlparser.statement.select.PlainSelect;
import net.sf.jsqlparser.statement.select.Select;
import net.sf.jsqlparser.statement.select.SelectItem;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 数据对比任务服务：创建校验、查询、触发执行、结果查询、SQL 字段解析
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DataCompareService {

    private final DataCompareTaskMapper taskMapper;
    private final DataCompareExecutionMapper executionMapper;
    private final DataCompareFieldResultMapper fieldResultMapper;
    private final CommandMapper commandMapper;
    private final Gson gson = new Gson();

    /**
     * 新建对比任务：校验配置 → 序列化为 config_json 落库
     */
    public DataCompareTask createTask(CompareTaskCreateRequest request) {
        validate(request);

        CompareScriptConfig config = request.getConfig();
        // 归一化 model 与模式一致
        String model = "TABLE".equalsIgnoreCase(request.getMode()) ? "table" : "sql";
        config.getSource().setModel(model);
        config.getTarget().setModel(model);

        DataCompareTask task = new DataCompareTask();
        task.setWorkspaceId(ContextHolder.getWorkspaceId());
        task.setName(request.getName().trim());
        task.setMode(model.toUpperCase());
        task.setConfigJson(gson.toJson(config));
        task.setStatus("CREATED");
        task.setCreator(StringUtils.isBlank(request.getCreator()) ? currentUsername() : request.getCreator());
        taskMapper.insert(task);
        log.info("创建数据对比任务成功, id: {}, name: {}", task.getId(), task.getName());
        return task;
    }

    public List<DataCompareTask> listTasks() {
        return taskMapper.findAll(ContextHolder.getWorkspaceId());
    }

    public DataCompareTask getTask(Long id) {
        DataCompareTask task = taskMapper.findById(id);
        if (task == null) {
            throw new IllegalArgumentException("对比任务不存在: " + id);
        }
        return task;
    }

    /**
     * 立即执行（手动触发）：创建执行记录 + 写 START 命令，返回执行记录 ID
     */
    public Long executeTask(Long taskId) {
        return executeTask(taskId, "MANUAL", null);
    }

    /**
     * 触发一次对比执行（对照 DataVines JobServiceImpl.executeJob）：
     * 并发防重（同 task 存在未完结执行则拒绝）→ 创建 PENDING 执行记录（带 trigger_type/schedule_time）
     * → 写 START 命令（不再直调线程池，由 TaskSchedulerThread 按槽位拉取执行）→ 返回 executionId。
     *
     * @param triggerType  MANUAL-手动 / SCHEDULE-定时
     * @param scheduleTime 定时触发的计划时间（手动传 null）
     */
    public Long executeTask(Long taskId, String triggerType, LocalDateTime scheduleTime) {
        DataCompareTask task = getTask(taskId);
        // 校验配置可解析（提前失败，避免创建无效执行记录）
        CompareScriptConfig config = gson.fromJson(task.getConfigJson(), CompareScriptConfig.class);
        if (config == null) {
            throw new IllegalStateException("对比任务配置解析失败: " + taskId);
        }
        // 并发防重：同任务存在 PENDING/RUNNING 执行则拒绝
        if (executionMapper.countUnfinishedByTaskId(taskId) > 0) {
            throw new IllegalStateException("该任务已有正在执行的实例，请等待完成后再试: " + taskId);
        }

        DataCompareExecution execution = new DataCompareExecution();
        execution.setTaskId(taskId);
        execution.setStatus(ExecutionStatus.PENDING.name());
        execution.setTriggerType(StringUtils.isBlank(triggerType) ? "MANUAL" : triggerType);
        execution.setScheduleTime(scheduleTime);
        executionMapper.insert(execution);

        // 写 START 命令，交由执行框架调度线程拉起
        Command command = new Command();
        command.setType(CommandType.START.name());
        command.setExecutionId(execution.getId());
        command.setPriority("MEDIUM");
        commandMapper.insert(command);

        log.info("提交对比执行命令, taskId: {}, executionId: {}, triggerType: {}",
                taskId, execution.getId(), execution.getTriggerType());
        return execution.getId();
    }

    /**
     * 终止执行（对照 DataVines kill）：校验状态为 PENDING/RUNNING → 写 KILL 命令
     * （定向投递到执行节点 execute_host），由调度线程拉取后交 manager 终止。
     */
    public void killExecution(Long executionId) {
        DataCompareExecution execution = executionMapper.findById(executionId);
        if (execution == null) {
            throw new IllegalArgumentException("执行记录不存在: " + executionId);
        }
        ExecutionStatus status = ExecutionStatus.of(execution.getStatus());
        if (status.typeIsFinished()) {
            throw new IllegalStateException("执行已结束（" + status.name() + "），无法终止: " + executionId);
        }

        Command command = new Command();
        command.setType(CommandType.KILL.name());
        command.setExecutionId(executionId);
        command.setExecuteHost(execution.getExecuteHost());
        command.setPriority("HIGH");
        commandMapper.insert(command);
        log.info("提交终止命令, executionId: {}, executeHost: {}", executionId, execution.getExecuteHost());
    }

    /**
     * 查询执行结果：执行记录 + 字段级结果 + Diff 明细
     */
    public Map<String, Object> getExecutionResult(Long executionId) {
        DataCompareExecution execution = executionMapper.findById(executionId);
        if (execution == null) {
            throw new IllegalArgumentException("执行记录不存在: " + executionId);
        }
        List<DataCompareFieldResult> fieldResults = fieldResultMapper.findByExecutionId(executionId);

        Map<String, Object> summary = null;
        if (StringUtils.isNotBlank(execution.getSummaryJson())) {
            summary = gson.fromJson(execution.getSummaryJson(),
                    new TypeToken<Map<String, Object>>() {}.getType());
        }
        List<Map<String, Object>> details = Collections.emptyList();
        if (StringUtils.isNotBlank(execution.getDetailJson())) {
            details = gson.fromJson(execution.getDetailJson(),
                    new TypeToken<List<Map<String, Object>>>() {}.getType());
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("execution", execution);
        result.put("summary", summary);
        result.put("fieldResults", fieldResults);
        result.put("details", details);
        return result;
    }

    public List<DataCompareExecution> listExecutions(Long taskId) {
        if (taskId != null) {
            return executionMapper.findByTaskId(taskId);
        }
        return executionMapper.findLatest(ContextHolder.getWorkspaceId(), 50);
    }

    /**
     * 解析 SELECT SQL 的输出字段，供 SQL 模式自动填充对比字段
     */
    public List<String> parseSqlColumns(String sql) {
        if (StringUtils.isBlank(sql)) {
            throw new IllegalArgumentException("SQL 语句不能为空");
        }
        String cleanSql = sql.trim();
        while (cleanSql.endsWith(";")) {
            cleanSql = cleanSql.substring(0, cleanSql.length() - 1).trim();
        }
        try {
            Statement statement = CCJSqlParserUtil.parse(cleanSql);
            if (!(statement instanceof Select)) {
                throw new IllegalArgumentException("仅支持 SELECT 语句");
            }
            Select select = (Select) statement;
            PlainSelect plainSelect = null;
            if (select instanceof PlainSelect) {
                plainSelect = (PlainSelect) select;
            } else if (select instanceof ParenthesedSelect) {
                Select inner = ((ParenthesedSelect) select).getSelect();
                if (inner instanceof PlainSelect) {
                    plainSelect = (PlainSelect) inner;
                }
            }
            if (plainSelect == null) {
                throw new IllegalArgumentException("暂不支持 UNION 等复合语句的字段解析，请手动指定对比字段");
            }

            List<String> columns = new ArrayList<>();
            for (SelectItem<?> item : plainSelect.getSelectItems()) {
                if (item.getExpression() instanceof AllColumns) {
                    throw new IllegalArgumentException("SELECT * 无法自动解析对比字段，请显式列出字段");
                }
                if (item.getAlias() != null && StringUtils.isNotBlank(item.getAlias().getName())) {
                    columns.add(stripQuotes(item.getAlias().getName()));
                } else if (item.getExpression() instanceof Column) {
                    columns.add(stripQuotes(((Column) item.getExpression()).getColumnName()));
                } else {
                    throw new IllegalArgumentException("存在无法解析的表达式列，请使用 AS 指定别名: " + item);
                }
            }
            return columns;
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            log.warn("parse sql error: {}", cleanSql, e);
            throw new IllegalArgumentException("SQL 解析失败: " + e.getMessage());
        }
    }

    private String stripQuotes(String name) {
        if (name == null) {
            return null;
        }
        String result = name.trim();
        if ((result.startsWith("`") && result.endsWith("`"))
                || (result.startsWith("\"") && result.endsWith("\""))
                || (result.startsWith("[") && result.endsWith("]"))) {
            result = result.substring(1, result.length() - 1);
        }
        return result;
    }

    // ==================== 校验 ====================

    private void validate(CompareTaskCreateRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("请求体不能为空");
        }
        if (StringUtils.isBlank(request.getName())) {
            throw new IllegalArgumentException("对比任务名称不能为空");
        }
        String mode = request.getMode();
        if (!"TABLE".equalsIgnoreCase(mode) && !"SQL".equalsIgnoreCase(mode)) {
            throw new IllegalArgumentException("对比模式必须为 TABLE 或 SQL");
        }
        CompareScriptConfig config = request.getConfig();
        if (config == null || config.getSource() == null || config.getTarget() == null) {
            throw new IllegalArgumentException("对比配置(source/target)不能为空");
        }

        boolean tableMode = "TABLE".equalsIgnoreCase(mode);
        validateSide(config.getSource(), tableMode, "A侧(source)");
        validateSide(config.getTarget(), tableMode, "B侧(target)");

        if (config.getSource().getDatasource_id() != null
                && !config.getSource().getDatasource_id().equals(config.getTarget().getDatasource_id())) {
            throw new IllegalArgumentException("当前仅支持 A/B 两侧为同一数据源的对比");
        }

        CompareSide src = config.getSource();
        CompareSide tgt = config.getTarget();
        if (isBlankList(src.getPrimary_key()) || isBlankList(tgt.getPrimary_key())) {
            throw new IllegalArgumentException("唯一键不能为空，若唯一键重复可能导致校验报告不可信");
        }
        if (src.getPrimary_key().size() != tgt.getPrimary_key().size()) {
            throw new IllegalArgumentException("A/B 两侧唯一键数量必须一致");
        }

        int equalCount = sizeOf(src.getColumn()) + sizeOf(src.getThreshold_column());
        if (equalCount == 0) {
            throw new IllegalArgumentException("至少需要一个对比字段（等值匹配或差值绝对值）");
        }
        if (sizeOf(src.getColumn()) != sizeOf(tgt.getColumn())) {
            throw new IllegalArgumentException("A/B 两侧等值匹配字段数量必须一致");
        }
        if (sizeOf(src.getThreshold_column()) != sizeOf(tgt.getThreshold_column())) {
            throw new IllegalArgumentException("A/B 两侧差值绝对值字段数量必须一致");
        }

        CompareSetting setting = config.getSetting();
        if (setting != null && setting.getThreshold() != null
                && (setting.getThreshold() < 0 || setting.getThreshold() > 1)) {
            throw new IllegalArgumentException("阈值必须在 0 ~ 1 之间");
        }
    }

    private void validateSide(CompareSide side, boolean tableMode, String label) {
        if (StringUtils.isBlank(side.getType())) {
            throw new IllegalArgumentException(label + "数据源类型不能为空");
        }
        if (!"hive".equalsIgnoreCase(side.getType()) && !"mysql".equalsIgnoreCase(side.getType())) {
            throw new IllegalArgumentException(label + "数据源类型目前仅支持 hive/mysql");
        }
        if (side.getDatasource_id() == null) {
            throw new IllegalArgumentException(label + "数据源不能为空");
        }
        if (tableMode) {
            if (StringUtils.isBlank(side.getDatabase()) || StringUtils.isBlank(side.getTable())) {
                throw new IllegalArgumentException(label + "库名/表名不能为空");
            }
            if (side.getPartition() != null) {
                for (String partition : side.getPartition()) {
                    if (StringUtils.isBlank(partition)) {
                        throw new IllegalArgumentException(label + "分区表达式不能为空，分区表至少选择一个分区");
                    }
                }
            }
        } else {
            if (StringUtils.isBlank(side.getSql())) {
                throw new IllegalArgumentException(label + " SQL 语句不能为空");
            }
        }
    }

    private boolean isBlankList(List<String> list) {
        return list == null || list.isEmpty();
    }

    private int sizeOf(List<String> list) {
        return list == null ? 0 : list.size();
    }

    /** 当前登录用户名（userId），未登录回退 system */
    private String currentUsername() {
        User user = ContextHolder.getUser();
        return (user != null && StringUtils.isNotBlank(user.getUserId())) ? user.getUserId() : "system";
    }
}
