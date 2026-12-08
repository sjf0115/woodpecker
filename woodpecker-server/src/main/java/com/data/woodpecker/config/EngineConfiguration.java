package com.data.woodpecker.config;

import com.woodpecker.engine.api.CompareExecutionEngine;
import com.woodpecker.engine.plugin.jdbc.JdbcPushDownCompareEngine;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 对比执行引擎装配：引擎插件不依赖 Spring，统一在此注册为 Bean。
 * 后续新增引擎实现（如异构数据源内存 join 引擎）在此追加 @Bean 即可。
 */
@Configuration
public class EngineConfiguration {

    @Bean
    public CompareExecutionEngine jdbcPushDownCompareEngine() {
        return new JdbcPushDownCompareEngine();
    }
}
