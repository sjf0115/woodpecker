package com.data.woodpecker.service;

import com.woodpecker.engine.api.CompareExecutionEngine;
import com.woodpecker.engine.api.entity.CompareEngineContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 对比引擎路由：按 supports() 选择首个能处理该上下文的引擎实现。
 * 本期仅有同源 SQL 下推引擎；后续异构数据源对比新增引擎插件后自动参与路由。
 */
@Service
@RequiredArgsConstructor
public class CompareEngineRouter {

    private final List<CompareExecutionEngine> engines;

    public CompareExecutionEngine route(CompareEngineContext context) {
        for (CompareExecutionEngine engine : engines) {
            if (engine.supports(context)) {
                return engine;
            }
        }
        throw new IllegalStateException("当前执行引擎仅支持 A/B 两侧为同一数据源，请选择相同数据源后重试");
    }
}
