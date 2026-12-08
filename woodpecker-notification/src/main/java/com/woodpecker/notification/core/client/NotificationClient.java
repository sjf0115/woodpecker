package com.woodpecker.notification.core.client;

import com.woodpecker.notification.api.entity.SlaNotificationMessage;
import com.woodpecker.notification.api.entity.SlaNotificationResult;
import com.woodpecker.notification.api.entity.SlaConfigMessage;
import com.woodpecker.notification.api.entity.SlaSenderMessage;

import java.util.Map;
import java.util.Set;

/**
 * 通知客户端接口。
 */
public interface NotificationClient {

    SlaNotificationResult notify(SlaNotificationMessage slaNotificationMessage, Map<SlaSenderMessage, Set<SlaConfigMessage>> config);

}
