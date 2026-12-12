package com.data.woodpecker.service;

import com.data.woodpecker.entity.DataCompareFieldResult;
import com.data.woodpecker.entity.DataCompareTask;
import com.data.woodpecker.mapper.DataCompareExecutionMapper;
import com.data.woodpecker.mapper.DataCompareFieldResultMapper;
import com.data.woodpecker.mapper.DataCompareTaskMapper;
import com.data.woodpecker.runner.core.TaskExecutionRequest;
import com.google.gson.Gson;
import com.woodpecker.engine.api.CompareExecutionEngine;
import com.woodpecker.engine.api.entity.CompareEngineContext;
import com.woodpecker.engine.api.entity.CompareResult;
import com.woodpecker.engine.api.entity.CompareScriptConfig;
import com.woodpecker.engine.api.entity.CompareScriptConfig.CompareSetting;
import com.woodpecker.engine.api.entity.FieldCompareResult;
import com.woodpecker.notification.api.entity.SlaConfigMessage;
import com.woodpecker.notification.api.entity.SlaNotificationMessage;
import com.woodpecker.notification.api.entity.SlaNotificationResult;
import com.woodpecker.notification.api.entity.SlaSenderMessage;
import com.woodpecker.notification.core.client.NotificationClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * 数据对比执行生命周期编排层。
 *
 * 职责边界：
 * - 对比计算语义（方言 SQL 组装、执行路由、diff 指标计算）在引擎层
 *   {@link CompareExecutionEngine}（本期为同源 SQL 下推引擎 JdbcPushDownCompareEngine）；
 * - 本类负责：执行体（阈值判定、结果落库、通知）与失败终态落库。
 *
 * 迁移说明（对照 DataVines）：
 * - 原裸线程池 + submitAsync 已由 runner 执行框架（TaskExecutionManager/Runner）接管，
 *   本类不再持有线程池，改为被 {@link com.data.woodpecker.runner.core.TaskExecutionRunner} 同步调用；
 * - {@link #executeSync} 只处理成功路径并落库，失败/取消直接抛异常，
 *   由框架统一决定重试或调用 {@link #finishAsFailed} 落终态；
 * - 状态置 RUNNING、开始时间、执行节点由框架 ack 阶段落库，本类不再重复；
 * - kill 通过 {@link CompareEngineContext#isCancelled()} 检查点协同终止（cancelFlag 由 Runner 传入）。
 *
 * 当前限制：A/B 两侧必须为同一数据源（由引擎 supports() 校验，
 * 后续异构数据源对比通过新增引擎插件扩展，本类无需改动）。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CompareEngine {

    private static final int DETAIL_LIMIT = 1000;

    /** 通知触发结果类型：通过 / 超阈值 / 失败 */
    private static final String OUTCOME_SUCCESS = "SUCCESS";
    private static final String OUTCOME_THRESHOLD_EXCEEDED = "THRESHOLD_EXCEEDED";
    private static final String OUTCOME_FAILED = "FAILED";

    private final ConnectorManager connectorManager;
    private final CompareEngineRouter engineRouter;
    private final DataCompareTaskMapper taskMapper;
    private final DataCompareExecutionMapper executionMapper;
    private final DataCompareFieldResultMapper fieldResultMapper;
    private final NotificationReceiverService notificationReceiverService;
    private final NotificationClient notificationClient;
    private final Gson gson = new Gson();

    /** 在执对比上下文（executionId → context）：kill 时据此主动中断底层 JDBC 查询 */
    private final ConcurrentHashMap<Long, CompareEngineContext> runningContexts = new ConcurrentHashMap<>();

    /**
     * 同步执行一次对比（由执行框架 TaskExecutionRunner 调用）。
     *
     * 只负责成功路径：引擎执行 → 阈值判定 → 结果落库(SUCCESS) → 通知；
     * 执行中通过 cancelFlag 检查点感知 kill；失败/取消直接抛异常，
     * 由框架统一决定重试或终态落库（{@link #finishAsFailed} / KILL）。
     *
     * @param request    执行请求（携带 task/config 快照与 executionId）
     * @param cancelFlag 取消标志（Runner 的 cancelled，kill 时置位）
     * @param taskLogger 执行独立日志（携带 uniqueId，SiftingAppender 分片落盘）
     */
    public void executeSync(TaskExecutionRequest request, AtomicBoolean cancelFlag, Logger taskLogger) throws Exception {
        Long executionId = request.getExecutionId();
        DataCompareTask task = request.getTask();
        CompareScriptConfig config = request.getConfig();

        CompareSetting setting = config.getSetting() == null ? new CompareSetting() : config.getSetting();
        double threshold = setting.getThreshold() == null ? 0.1 : setting.getThreshold();

        CompareEngineContext context = CompareEngineContext.builder()
                .connectorProvider(connectorManager)
                .sourceDatasourceId(config.getSource() == null ? null : config.getSource().getDatasource_id())
                .targetDatasourceId(config.getTarget() == null ? null : config.getTarget().getDatasource_id())
                .config(config)
                .detailLimit(DETAIL_LIMIT)
                .cancelFlag(cancelFlag == null ? new AtomicBoolean(false) : cancelFlag)
                .build();

        // 注册在执上下文：kill 时 cancelExecution 据此调用 context.cancel() 主动中断底层 JDBC 查询
        runningContexts.put(executionId, context);
        try {
            CompareExecutionEngine engine = engineRouter.route(context);
            taskLogger.info("对比执行 {} 路由到引擎 {}", executionId, engine.getClass().getSimpleName());
            CompareResult result = engine.execute(context);

            // 阈值判定 + 字段级结果落库（引擎已完成指标计算，此处只判 pass）
            fieldResultMapper.deleteByExecutionId(executionId);
            boolean allPass = true;
            for (FieldCompareResult field : result.getFieldResults()) {
                boolean pass = field.getDiffRatio() <= threshold;
                allPass &= pass;
                insertFieldResult(executionId, field, pass);
            }

            Map<String, Object> summary = result.toSummaryMap();
            summary.put("pass", allPass);

            String detailJson = result.getDetailRows().isEmpty() ? null : gson.toJson(result.getDetailRows());
            executionMapper.updateFinish(executionId, "SUCCESS", null,
                    gson.toJson(summary), detailJson, joinSqls(result.getExecutedSqls()), LocalDateTime.now());
            taskMapper.updateStatus(task.getId(), "SUCCESS");
            taskLogger.info("对比执行 {} 完成，全部字段通过={}", executionId, allPass);

            // 执行完成，按阈值判定结果触发通知（通过 / 超阈值）
            sendNotification(task, setting, executionId,
                    allPass ? OUTCOME_SUCCESS : OUTCOME_THRESHOLD_EXCEEDED, summary, threshold, null);
        } finally {
            runningContexts.remove(executionId);
        }
    }

    /**
     * 主动取消指定执行（由 {@link com.data.woodpecker.runner.core.TaskExecutionRunner#kill()} 调用）：
     * 查在执上下文 → {@link CompareEngineContext#cancel()}（置取消标志 + statement.cancel() 中断阻塞查询）。
     * 上下文不存在（未开始/已结束）则为无操作，终态由执行框架其它路径落库。
     */
    public void cancelExecution(Long executionId) {
        CompareEngineContext context = runningContexts.get(executionId);
        if (context != null) {
            context.cancel();
        }
    }

    /**
     * 重试用尽的失败终态落库 + 失败通知（由执行框架 TaskExecutionManager 在 response 阶段调用）。
     *
     * 对照 DataVines 的 sendErrorEmail + updateJobExecutionAndRemoveCache：
     * 引擎执行抛异常且重试次数用尽时，回写 FAILED 并发失败通知。
     */
    public void finishAsFailed(TaskExecutionRequest request, String errorMsg) {
        Long executionId = request.getExecutionId();
        DataCompareTask task = request.getTask();
        CompareScriptConfig config = request.getConfig();
        CompareSetting setting = (config != null && config.getSetting() != null)
                ? config.getSetting() : new CompareSetting();
        double threshold = setting.getThreshold() == null ? 0.1 : setting.getThreshold();

        executionMapper.updateFinish(executionId, "FAILED", truncate(errorMsg, 4000),
                null, null, null, LocalDateTime.now());
        if (task != null) {
            taskMapper.updateStatus(task.getId(), "FAILED");
            sendNotification(task, setting, executionId, OUTCOME_FAILED, null, threshold,
                    new RuntimeException(errorMsg));
        }
    }

    private void insertFieldResult(Long executionId, FieldCompareResult field, boolean pass) {
        DataCompareFieldResult entity = new DataCompareFieldResult();
        entity.setExecutionId(executionId);
        entity.setSourceField(field.getSourceField());
        entity.setTargetField(field.getTargetField());
        entity.setDiffType(field.getDiffType());
        entity.setMatchedRows(field.getMatchedRows());
        entity.setMismatchedRows(field.getMismatchedRows());
        entity.setDiffRatio(field.getDiffRatio());
        entity.setPass(pass);
        fieldResultMapper.insert(entity);
    }

    private String joinSqls(List<String> sqls) {
        if (sqls == null) {
            return null;
        }
        List<String> nonBlank = new ArrayList<>();
        for (String sql : sqls) {
            if (StringUtils.isNotBlank(sql)) {
                nonBlank.add(sql);
            }
        }
        return nonBlank.isEmpty() ? null : String.join(";\n\n", nonBlank);
    }

    private String truncate(String message, int maxLength) {
        if (message == null) {
            return null;
        }
        return message.length() <= maxLength ? message : message.substring(0, maxLength);
    }

    /**
     * 按 workspace 通知配置发送对比结果通知。
     * 仅当 setting.notification_enabled=true 且任务归属 workspace 存在通知配置时发送；
     * 通知失败不影响对比主流程（吞异常仅记日志）。
     *
     * @param outcome OUTCOME_SUCCESS / OUTCOME_THRESHOLD_EXCEEDED / OUTCOME_FAILED
     */
    private void sendNotification(DataCompareTask task, CompareSetting setting, Long executionId,
                                  String outcome, Map<String, Object> summary, double threshold, Exception error) {
        if (setting == null || !Boolean.TRUE.equals(setting.getNotification_enabled())) {
            return;
        }
        Long workspaceId = task.getWorkspaceId();
        if (workspaceId == null) {
            log.warn("compare task {} has no workspaceId, skip notification", task.getId());
            return;
        }
        try {
            Map<SlaSenderMessage, Set<SlaConfigMessage>> config =
                    notificationReceiverService.getNotificationConfigByWorkspace(workspaceId);
            if (config == null || config.isEmpty()) {
                log.info("workspace {} has no notification receiver config, skip compare notification", workspaceId);
                return;
            }
            SlaNotificationMessage message = new SlaNotificationMessage();
            message.setSubject(buildNotificationSubject(task, outcome));
            message.setMessage(buildNotificationMessage(task, executionId, outcome, summary, threshold, error));
            SlaNotificationResult notifyResult = notificationClient.notify(message, config);
            log.info("compare task {} execution {} notification sent, outcome={}, status={}",
                    task.getId(), executionId, outcome, notifyResult == null ? null : notifyResult.getStatus());
        } catch (Exception ex) {
            log.error("compare task {} execution {} send notification error", task.getId(), executionId, ex);
        }
    }

    private String buildNotificationSubject(DataCompareTask task, String outcome) {
        String taskName = task.getName() == null ? ("任务" + task.getId()) : task.getName();
        return "【数据对比" + outcomeLabel(outcome) + "】" + taskName;
    }

    /**
     * 组装通知正文：List&lt;String&gt; 序列化为 JSON 数组字符串，
     * email/wecombot 插件按 JSON 数组逐行渲染。
     */
    private String buildNotificationMessage(DataCompareTask task, Long executionId, String outcome,
                                            Map<String, Object> summary, double threshold, Exception error) {
        List<String> messages = new ArrayList<>();
        messages.add("任务名称 : " + (task.getName() == null ? "-" : task.getName()));
        messages.add("任务ID : " + task.getId());
        messages.add("执行ID : " + executionId);
        if (task.getMode() != null) {
            messages.add("对比模式 : " + task.getMode());
        }
        messages.add("执行结果 : " + outcomeLabel(outcome));
        messages.add("差异率阈值 : " + threshold);
        if (summary != null) {
            messages.add("对比概况 : " + gson.toJson(summary));
        }
        if (error != null) {
            messages.add("错误信息 : " + truncate(error.getMessage(), 500));
        }
        messages.add("执行时间 : " + LocalDateTime.now());
        return gson.toJson(messages);
    }

    private String outcomeLabel(String outcome) {
        if (outcome == null) {
            return "未知";
        }
        switch (outcome) {
            case OUTCOME_SUCCESS:
                return "通过";
            case OUTCOME_THRESHOLD_EXCEEDED:
                return "超阈值";
            case OUTCOME_FAILED:
                return "失败";
            default:
                return outcome;
        }
    }
}
