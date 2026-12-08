package com.data.woodpecker.utils;

import com.data.woodpecker.entity.User;
import com.woodpecker.core.constant.WoodpeckerConstants;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 请求级上下文，基于 ThreadLocal 保存当前登录用户 / token。
 * 由 AuthenticationInterceptor 在 preHandle 写入、afterCompletion 清理。
 */
@Slf4j
public class ContextHolder {

    private static final ThreadLocal<Map<String, Object>> THREAD_LOCAL = new ThreadLocal<>();

    public static Long getUserId() {
        Object obj = getContext().get(WoodpeckerConstants.LOGIN_USER);
        User user = null == obj ? null : (User) obj;
        return null == user ? null : user.getId();
    }

    /**
     * 获取当前请求的工作空间ID（由拦截器从 workspace_id 请求头写入）。
     * 业务隔离统一从此处取用，未传则为 null（查询将返回空集，避免跨空间泄露）。
     */
    public static Long getWorkspaceId() {
        Object obj = getContext().get(WoodpeckerConstants.WORKSPACE_ID);
        return null == obj ? null : (Long) obj;
    }

    /**
     * 移除上下文信息
     */
    public static void removeAll() {
        Map<String, Object> context = getContext();
        if (null != context) {
            context.clear();
        }
        THREAD_LOCAL.remove();
    }

    /**
     * 移除指定 key 的上下文信息
     */
    public static void removeByKey(String key) {
        Map<String, Object> context = getContext();
        if (null != context) {
            context.remove(key);
        }
    }

    /**
     * 获取当前线程上下文
     */
    public static Map<String, Object> getContext() {
        Map<String, Object> currentContext = THREAD_LOCAL.get();
        if (null == currentContext) {
            Map<String, Object> concurrentHashMap = new ConcurrentHashMap<>();
            THREAD_LOCAL.set(concurrentHashMap);
            return concurrentHashMap;
        }
        return currentContext;
    }

    /**
     * 设置参数
     */
    public static void setParam(String key, Object value) {
        Map<String, Object> context = getContext();
        context.put(key, value);
    }

    /**
     * 获取参数
     */
    public static Object getParam(String key) {
        Map<String, Object> context = getContext();
        return context.get(key);
    }

    /**
     * 获取当前登录用户
     */
    public static User getUser() {
        Object obj = getContext().get(WoodpeckerConstants.LOGIN_USER);
        return null == obj ? null : (User) obj;
    }
}
