package com.woodpecker.notification.plugins.dingtalk;

/**
 * 钉钉通知相关常量。
 */
public class DingTalkConstants {

    private DingTalkConstants() {
        throw new IllegalStateException(DingTalkConstants.class.getName());
    }

    public static final String DING_TALK_MSG_TYPE_TEXT = "text";

    public static final String DING_TALK_MSG_TYPE_MARKDOWN = "markdown";

    public static final String MSG_TYPE = "msgtype";
}
