package com.woodpecker.engine.api.plugin;

import java.io.Serializable;

import com.woodpecker.common.config.CheckResult;
import com.woodpecker.common.config.Config;

/**
 * 引擎插件根接口（对照 DataVines Plugin）：统一配置注入与配置自检能力
 */
public interface Plugin extends Serializable {

    void setConfig(Config config);

    Config getConfig();

    CheckResult checkConfig();
}
