package com.woodpecker.notification.core.client.impl;

import com.woodpecker.notification.api.entity.SlaNotificationMessage;
import com.woodpecker.notification.api.entity.SlaNotificationResult;
import com.woodpecker.notification.api.entity.SlaConfigMessage;
import com.woodpecker.notification.api.entity.SlaSenderMessage;
import com.woodpecker.notification.core.NotificationManager;
import com.woodpecker.notification.core.client.NotificationClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Objects;
import java.util.Set;

@Component
public class NotificationClientImpl implements NotificationClient {

    @Autowired
    private NotificationManager notificationManager;

    @Override
    public SlaNotificationResult notify(SlaNotificationMessage slaNotificationMessage, Map<SlaSenderMessage, Set<SlaConfigMessage>> config) {
        SlaNotificationResult result = notificationManager.notify(slaNotificationMessage, config);
        return result;
    }

}
