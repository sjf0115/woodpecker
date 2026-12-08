package com.woodpecker.notification.plugins.lark;

/**
 * 飞书通知相关常量。
 */
public class LarkConstants {

    private LarkConstants() {
        throw new IllegalStateException(LarkConstants.class.getName());
    }

    public static final String MSG_TYPE = "msg_type";
    public static final String DEFAULT_MSG_TYPE = "interactive";
    public static final String CARD = "card";

    public static final String LARK_API = "https://open.feishu.cn/open-apis";
    public static final String GROUP_HOOK_URL = "/bot/v2/hook/%s";
    public static final String ACCESS_TOKEN_QUERY_URL = "/auth/v3/tenant_access_token/internal";
    public static final String USER_OPEN_ID_QUERY_URL = "/contact/v3/users/batch_get_id";
    public static final String MESSAGES_URL = "/im/v1/messages?receive_id_type=open_id";
}
