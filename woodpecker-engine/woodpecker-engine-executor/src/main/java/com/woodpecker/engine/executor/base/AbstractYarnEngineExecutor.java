package com.woodpecker.engine.executor.base;

import com.woodpecker.common.utils.YarnUtils;
import com.woodpecker.engine.executor.process.ShellCommandProcess;
import org.apache.commons.lang3.StringUtils;

import java.io.IOException;

public abstract class AbstractYarnEngineExecutor extends AbstractEngineExecutor {

    protected ShellCommandProcess shellCommandProcess;

    @Override
    public void cancel() throws Exception {
        cancel = true;
        shellCommandProcess.cancel();
        killYarnApplication();
    }

    private void killYarnApplication() {
        try {
            String applicationId = YarnUtils.getYarnAppId(jobExecutionRequest.getTenantCode(), jobExecutionRequest.getJobExecutionUniqueId());

            if (StringUtils.isNotEmpty(applicationId)) {
                // sudo -u user command to run command
                String cmd = String.format("sudo -u %s yarn application -kill %s", jobExecutionRequest.getTenantCode(), applicationId);
                logger.info("yarn application -kill {}", applicationId);
                Runtime.getRuntime().exec(cmd);
            }

        } catch (IOException e) {
            logger.info("kill attempt failed." + e.getMessage(), e);
        }
    }
}
