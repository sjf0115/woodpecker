package com.woodpecker.notification.plugin.lark.entity;

import lombok.Data;
import lombok.ToString;

import java.util.Objects;

@Data
@ToString
public class ReceiverConfig {

    /**
     * Feishu Group Name
     */
    private String groupName;

    /**
     * Feishu webhook
     */
    private String webhook;

    /**
     * Is it @ everyone
     */
    private Boolean atAll;

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        ReceiverConfig that = (ReceiverConfig) o;
        return Objects.equals(webhook, that.webhook) && atAll == that.atAll;
    }

    @Override
    public int hashCode() {
        return Objects.hash(webhook, atAll);
    }
}
