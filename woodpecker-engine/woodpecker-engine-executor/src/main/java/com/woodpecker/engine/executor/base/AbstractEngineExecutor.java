package com.woodpecker.engine.executor.base;

import com.woodpecker.common.entity.JobExecutionRequest;
import com.woodpecker.common.entity.ProcessResult;
import com.woodpecker.engine.api.engine.EngineExecutor;
import org.slf4j.Logger;

import java.util.List;

public abstract class AbstractEngineExecutor implements EngineExecutor {

    protected JobExecutionRequest jobExecutionRequest;

    protected Logger logger;

    protected volatile boolean cancel = false;

    protected ProcessResult processResult;

    public AbstractEngineExecutor() {

    }

    public void logHandle(List<String> logs) {
        // note that the "new line" is added here to facilitate log parsing
        logger.info(" -> {}", String.join("\n\t", logs));
    }

    @Override
    public boolean isCancel() throws Exception {
        return cancel;
    }

    protected abstract String buildCommand();
}
