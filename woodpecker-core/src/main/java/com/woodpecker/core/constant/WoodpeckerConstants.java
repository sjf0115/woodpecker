package com.woodpecker.core.constant;

/**
 * 认证与多租户相关常量：仅保留认证/工作空间/通用常量。
 */
public class WoodpeckerConstants {

    public static String TOKEN = "token";

    public static String LOGIN_USER = "login_user";

    public static String WORKSPACE_ID = "workspace_id";

    public static String DATASOURCE_ID = "datasource_id";

    public static String JOB_ID = "job_id";

    /**
     * string true
     */
    public static final String STRING_TRUE = "true";

    /**
     * string false
     */
    public static final String STRING_FALSE = "false";

    /**
     * underline  "_"
     */
    public static final String UNDERLINE = "_";

    /**
     * controller 均以 /api 开头(如 /api/datasource)，故对齐为 /api。拦截器据此注册 /api/**。
     */
    public static final String BASE_API_PATH = "/api";

    public static final String TOKEN_PREFIX = "Bearer";

    public static final String TOKEN_HEADER_STRING = "Authorization";

    public static final String TOKEN_USER_NAME = "un";

    public static final String TOKEN_USER_PASSWORD = "up";

    public static final String TOKEN_CREATE_TIME = "ct";

    public static final String TOKEN_VERIFICATION_CODE = "token_verification_code";

    public static final String EMPTY = "";

    /**
     * date format of yyyy-MM-dd HH:mm:ss
     */
    public static final String YYYY_MM_DD_HH_MM_SS = "yyyy-MM-dd HH:mm:ss";

    public static final String LOCALE_LANGUAGE_COOKIE = "language";
}
