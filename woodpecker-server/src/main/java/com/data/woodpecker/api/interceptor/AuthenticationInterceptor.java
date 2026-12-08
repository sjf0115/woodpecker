package com.data.woodpecker.api.interceptor;

import com.data.woodpecker.annotation.AuthIgnore;
import com.data.woodpecker.annotation.CheckTokenExist;
import com.data.woodpecker.entity.User;
import com.data.woodpecker.service.AccessTokenService;
import com.data.woodpecker.service.UserService;
import com.data.woodpecker.utils.ContextHolder;
import com.woodpecker.core.constant.WoodpeckerConstants;
import com.woodpecker.core.enums.Status;
import com.woodpecker.core.exception.WoodpeckerServerException;
import com.woodpecker.core.utils.TokenManager;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StringUtils;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.lang.reflect.Method;

/**
 * 登录鉴权拦截器。
 * 校验 Authorization 头中的 JWT，解析出 User 写入 ContextHolder；afterCompletion 清理 ThreadLocal。
 * 标注 @AuthIgnore 的方法直接放行；标注 @CheckTokenExist 的方法额外校验长期令牌是否存在。
 */
@Slf4j
public class AuthenticationInterceptor implements HandlerInterceptor {

    @Resource
    private TokenManager tokenManager;

    @Resource
    private UserService userService;

    @Resource
    private AccessTokenService accessTokenService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {

        HandlerMethod handlerMethod;
        try {
            handlerMethod = (HandlerMethod) handler;
        } catch (Exception e) {
            response.setStatus(Status.REQUEST_ERROR.getCode());
            return false;
        }

        Method method = handlerMethod.getMethod();

        AuthIgnore ignoreAuthMethod = method.getAnnotation(AuthIgnore.class);
        if (null != ignoreAuthMethod) {
            return true;
        }

        CheckTokenExist checkTokenExist = method.getAnnotation(CheckTokenExist.class);

        String token = request.getHeader(WoodpeckerConstants.TOKEN_HEADER_STRING);
        if (!StringUtils.hasText(token)) {
            token = request.getParameter(WoodpeckerConstants.TOKEN_HEADER_STRING);
            if (!StringUtils.hasText(token)) {
                throw new WoodpeckerServerException(Status.TOKEN_IS_NULL_ERROR);
            }
        }

        if (checkTokenExist != null) {
            if (!accessTokenService.checkTokenExist(token)) {
                throw new WoodpeckerServerException(Status.INVALID_TOKEN, token);
            }
        }

        String username = tokenManager.getUsername(token);
        User user = userService.getByUsername(username);
        if (null == user) {
            throw new WoodpeckerServerException(Status.INVALID_TOKEN, token);
        }
        request.setAttribute(WoodpeckerConstants.LOGIN_USER, user);

        if (!tokenManager.validateToken(token, username, tokenManager.getPassword(token))) {
            throw new WoodpeckerServerException(Status.INVALID_TOKEN, token);
        }

        ContextHolder.setParam(WoodpeckerConstants.LOGIN_USER, user);
        ContextHolder.setParam(WoodpeckerConstants.TOKEN, token);

        // 读取工作空间上下文（前端在业务请求头携带 workspace_id），供业务数据隔离使用
        String workspaceId = request.getHeader(WoodpeckerConstants.WORKSPACE_ID);
        if (StringUtils.hasText(workspaceId)) {
            try {
                ContextHolder.setParam(WoodpeckerConstants.WORKSPACE_ID, Long.parseLong(workspaceId.trim()));
            } catch (NumberFormatException e) {
                log.warn("非法的 workspace_id 请求头: {}", workspaceId);
            }
        }

        return true;
    }

    @Override
    public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler,
                           ModelAndView modelAndView) {
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler,
                                Exception ex) {
        ContextHolder.removeAll();
    }
}
