package com.woodpecker.engine.api.env;

import com.woodpecker.spi.SPI;
import com.woodpecker.engine.api.plugin.Plugin;

/**
 * 运行时环境（对照 DataVines RuntimeEnvironment）：SPI 扩展点，提供执行体获取与准备钩子
 */
@SPI
public interface RuntimeEnvironment extends Plugin {

    void prepare();

    Execution getExecution();
}
