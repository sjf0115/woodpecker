package com.woodpecker.engine.api.entity;

import com.woodpecker.engine.api.ConnectorProvider;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.sql.Statement;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

/**
 * 对比引擎执行上下文：引擎执行所需的全部输入。
 *
 * 不携带具体 Dialect/Executor，由引擎通过 ConnectorProvider 按需获取，
 * 因此接口对后续异构数据源对比零改动。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CompareEngineContext {

    /** 数据源资源提供者（server 层实现） */
    private ConnectorProvider connectorProvider;

    /** A 侧数据源业务ID */
    private String sourceDatasourceId;

    /** B 侧数据源业务ID */
    private String targetDatasourceId;

    /** 对比配置 */
    private CompareScriptConfig config;

    /** Diff 明细最大行数 */
    @Builder.Default
    private int detailLimit = 1000;

    /**
     * 取消标志：执行框架 kill 时置位，引擎在各 SQL 执行检查点轮询感知取消。
     * 由 server 层的 TaskExecutionRunner 传入其 cancelled 标志，实现协同终止。
     */
    @Builder.Default
    private AtomicBoolean cancelFlag = new AtomicBoolean(false);

    /**
     * 当前正在执行的 JDBC Statement（每次查询由引擎通过 SqlUtils 发布进来，语句结束即清空）。
     * kill 时由 {@link #cancel()} 调用 {@link Statement#cancel()} 主动中断阻塞中的查询，
     * 弥补「JDBC 阻塞读不响应线程 interrupt、检查点只能在语句间隙生效」的局限。
     * 因引擎为单例，该 per-execution 状态置于上下文而非引擎实例。
     */
    @Builder.Default
    private AtomicReference<Statement> currentStatement = new AtomicReference<>();

    /** 检查点：是否已被请求取消 */
    public boolean isCancelled() {
        return (cancelFlag != null && cancelFlag.get()) || Thread.currentThread().isInterrupted();
    }

    /**
     * 主动取消：置取消标志 + 中断当前 JDBC 查询（尽力终止）。
     * 由 server 层 CompareEngine.cancelExecution 在收到 kill 时于独立线程调用。
     */
    public void cancel() {
        if (cancelFlag != null) {
            cancelFlag.set(true);
        }
        Statement statement = currentStatement == null ? null : currentStatement.get();
        if (statement != null) {
            try {
                statement.cancel();
            } catch (Exception ignore) {
                // 尽力终止：cancel 失败不阻断，检查点仍会依据 cancelFlag 感知取消
            }
        }
    }
}
