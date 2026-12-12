package com.woodpecker.engine.api.component;

import com.woodpecker.spi.SPI;
import com.woodpecker.engine.api.env.RuntimeEnvironment;
import com.woodpecker.engine.api.plugin.Plugin;

/**
 * 执行组件根接口（对照 DataVines Component）：source/transform/sink 的公共父接口
 */
@SPI
public interface Component extends Plugin {
    void prepare(RuntimeEnvironment env) throws Exception;
}
