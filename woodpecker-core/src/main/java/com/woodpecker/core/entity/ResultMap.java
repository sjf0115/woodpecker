package com.woodpecker.core.entity;

import com.woodpecker.core.constant.WoodpeckerConstants;
import com.woodpecker.core.enums.Status;
import com.woodpecker.core.exception.WoodpeckerServerException;
import com.woodpecker.core.utils.TokenManager;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;

/**
 * 统一响应载体。
 * 结构：code / msg / data / token。支持登录发 token 与请求刷新 token。
 * 与 woodpecker 现有的 com.data.woodpecker.common.Result 共存。
 */
public class ResultMap extends HashMap<String, Object> {

    public static final String EMPTY = "";

    @Getter
    private int code;

    private TokenManager tokenManager;

    public ResultMap() {
    }

    public ResultMap(TokenManager tokenManager) {
        this.tokenManager = tokenManager;
    }

    public ResultMap success() {
        this.code = 200;
        this.put("code", this.code);
        this.put("msg", "Success");
        this.put("data", EMPTY);
        return this;
    }

    public ResultMap successWithToken(String username, String password) {
        this.code = 200;
        this.put("code", this.code);
        this.put("msg", "Success");
        this.put("data", EMPTY);
        this.put("token", this.tokenManager.generateToken(username, password));
        return this;
    }

    public ResultMap successAndRefreshToken(HttpServletRequest request) {
        String token = request.getHeader(WoodpeckerConstants.TOKEN_HEADER_STRING);
        if (StringUtils.isEmpty(token)) {
            token = (String) request.getAttribute(WoodpeckerConstants.TOKEN_HEADER_STRING);
            if (StringUtils.isEmpty(token)) {
                token = request.getParameter(WoodpeckerConstants.TOKEN_HEADER_STRING);
                if (StringUtils.isEmpty(token)) {
                    throw new WoodpeckerServerException(Status.TOKEN_IS_NULL_ERROR);
                }
            }
        }
        this.code = Status.SUCCESS.getCode();
        this.put("code", this.code);
        this.put("msg", "Success");
        this.put("token", this.tokenManager.refreshToken(token));
        this.put("data", EMPTY);
        return this;
    }

    public ResultMap fail() {
        this.code = 400;
        this.put("code", code);
        this.put("data", EMPTY);
        return this;
    }

    public ResultMap fail(int code) {
        this.code = code;
        this.put("code", code);
        this.put("data", EMPTY);
        return this;
    }

    public ResultMap failAndRefreshToken(HttpServletRequest request) {
        this.code = Status.FAIL.getCode();
        this.put("code", code);
        this.put("msg", Status.FAIL.getMsg());

        String token = request.getHeader(WoodpeckerConstants.TOKEN_HEADER_STRING);
        if (StringUtils.isEmpty(token)) {
            token = (String) request.getAttribute(WoodpeckerConstants.TOKEN_HEADER_STRING);
            if (StringUtils.isEmpty(token)) {
                token = request.getParameter(WoodpeckerConstants.TOKEN_HEADER_STRING);
                if (StringUtils.isEmpty(token)) {
                    throw new WoodpeckerServerException(Status.TOKEN_IS_NULL_ERROR);
                }
            }
        }

        if (!StringUtils.isEmpty(token)) {
            this.put("token", this.tokenManager.refreshToken(token));
        }
        this.put("data", EMPTY);
        return this;
    }

    public ResultMap message(String message) {
        this.put("msg", message);
        return this;
    }

    public ResultMap payload(Object object) {
        this.put("data", null == object ? EMPTY : object);
        return this;
    }

}
