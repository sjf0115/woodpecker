package com.woodpecker.engine.api.engine;

import com.woodpecker.common.entity.JobExecutionRequest;
import org.slf4j.Logger;

import com.woodpecker.common.config.Configurations;
import com.woodpecker.common.entity.ProcessResult;
import com.woodpecker.spi.SPI;

/**
 * 引擎的统一生命周期
 */
@SPI
public interface EngineExecutor {
    // 注入"这一次执行"的上下文——jobExecutionRequest（含配置、engineType、唯一 ID）、logger、configurations。
    void init(JobExecutionRequest jobExecutionRequest, Logger logger, Configurations configurations) throws Exception;
    // 真正执行
    void execute() throws Exception;
    // 收尾钩子
    void after() throws Exception;
    // 协作式取消
    void cancel() throws Exception;
    boolean isCancel() throws Exception;
    // 把执行结果和请求回吐给调度层
    ProcessResult getProcessResult();
    JobExecutionRequest getTaskRequest();
}
