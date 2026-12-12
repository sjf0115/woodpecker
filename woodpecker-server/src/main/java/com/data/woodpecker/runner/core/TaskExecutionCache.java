package com.data.woodpecker.runner.core;

import java.util.concurrent.ConcurrentHashMap;

/**
 * 执行上下文缓存（对照 DataVines JobExecutionCache，单例）。
 *
 * 缓存本节点正在执行的 executionId → TaskExecutionContext，
 * 供 kill 命令按 executionId 反查 Runner 定向终止。
 */
public class TaskExecutionCache {

    private final ConcurrentHashMap<Long, TaskExecutionContext> cache = new ConcurrentHashMap<>();

    private TaskExecutionCache() {
    }

    private static class Singleton {
        static final TaskExecutionCache INSTANCE = new TaskExecutionCache();
    }

    public static TaskExecutionCache getInstance() {
        return Singleton.INSTANCE;
    }

    public TaskExecutionContext getById(Long executionId) {
        return cache.get(executionId);
    }

    public void cache(TaskExecutionContext context) {
        cache.put(context.getRequest().getExecutionId(), context);
    }

    public void remove(Long executionId) {
        cache.remove(executionId);
    }
}
