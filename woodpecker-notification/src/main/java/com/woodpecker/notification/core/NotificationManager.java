package com.woodpecker.notification.core;

import com.woodpecker.common.exception.WoodpeckerException;
import com.woodpecker.notification.api.entity.SlaNotificationMessage;
import com.woodpecker.notification.api.entity.SlaNotificationResult;
import com.woodpecker.notification.api.entity.SlaConfigMessage;
import com.woodpecker.notification.api.entity.SlaSenderMessage;
import com.woodpecker.notification.api.spi.SlasHandlerPlugin;
import com.woodpecker.spi.PluginLoader;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * 通知管理器：根据发送渠道类型加载对应 SPI 插件并发送。
 */
@Component
@Slf4j
public class NotificationManager {

    private final Set<String> supportedPlugins;

    public NotificationManager() {
        supportedPlugins = PluginLoader
                .getPluginLoader(SlasHandlerPlugin.class)
                .getSupportedPlugins();
    }

    public SlaNotificationResult notify(SlaNotificationMessage slaNotificationMessage, Map<SlaSenderMessage, Set<SlaConfigMessage>> config) {
        if (config == null || config.isEmpty()) {
            throw new WoodpeckerException("message cannot be send without sender and receiver");
        }
        SlaNotificationResult result = new SlaNotificationResult();
        result.setStatus(true);

        for (Map.Entry<SlaSenderMessage, Set<SlaConfigMessage>> entry : config.entrySet()) {
            String type = entry.getKey().getType();
            if (!supportedPlugins.contains(type)) {
                throw new WoodpeckerException("sender type not support of " + type);
            }
            SlasHandlerPlugin handlerPlugin = PluginLoader
                    .getPluginLoader(SlasHandlerPlugin.class)
                    .getOrCreatePlugin(type);
            Map<SlaSenderMessage, Set<SlaConfigMessage>> senderEntity = new HashMap<>();
            senderEntity.put(entry.getKey(), entry.getValue());
            SlaNotificationResult entryResult = handlerPlugin.notify(slaNotificationMessage, senderEntity);
            result.merge(entryResult);
        }
        return result;
    }

}
