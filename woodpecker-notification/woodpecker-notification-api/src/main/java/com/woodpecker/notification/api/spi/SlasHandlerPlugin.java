package com.woodpecker.notification.api.spi;

import com.woodpecker.notification.api.entity.SlaConfigMessage;
import com.woodpecker.notification.api.entity.SlaNotificationMessage;
import com.woodpecker.notification.api.entity.SlaNotificationResult;
import com.woodpecker.notification.api.entity.SlaSenderMessage;
import com.woodpecker.spi.SPI;

import java.util.Map;
import java.util.Set;

@SPI
public interface SlasHandlerPlugin {

    /**
     * save message to db then send message to receiver , return the status finally
     * @param slaNotificationMessage issue message a
     * @return send status
     */
    SlaNotificationResult notify(SlaNotificationMessage slaNotificationMessage, Map<SlaSenderMessage, Set<SlaConfigMessage>> config);

    String getConfigSenderJson();

    String getConfigJson();

}
