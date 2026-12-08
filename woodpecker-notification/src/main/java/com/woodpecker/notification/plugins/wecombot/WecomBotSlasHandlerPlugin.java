package com.woodpecker.notification.plugins.wecombot;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.woodpecker.common.param.form.PluginParams;
import com.woodpecker.common.param.form.Validate;
import com.woodpecker.common.param.form.type.InputParam;
import com.woodpecker.common.utils.JSONUtils;
import com.woodpecker.notification.api.entity.*;
import com.woodpecker.notification.api.spi.SlasHandlerPlugin;
import com.woodpecker.notification.plugins.wecombot.entity.ReceiverConfig;
import lombok.extern.slf4j.Slf4j;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 企业微信机器人通知渠道插件。
 */
@Slf4j
public class WecomBotSlasHandlerPlugin implements SlasHandlerPlugin {
    @Override
    public SlaNotificationResult notify(SlaNotificationMessage slaNotificationMessage, Map<SlaSenderMessage, Set<SlaConfigMessage>> config) {
        Set<SlaSenderMessage> wecomBotSenderSet = config.keySet().stream().filter(x -> "wecombot".equals(x.getType())).collect(Collectors.toSet());
        SlaNotificationResult result = new SlaNotificationResult();
        ArrayList<SlaNotificationResultRecord> records = new ArrayList<>();
        result.setStatus(true);
        String subject = slaNotificationMessage.getSubject();
        String message = slaNotificationMessage.getMessage();
        for (SlaSenderMessage senderMessage : wecomBotSenderSet) {
            WecomBotSender wecomBotSender = new WecomBotSender();
            Set<SlaConfigMessage> slaConfigMessageSet = config.get(senderMessage);
            HashSet<ReceiverConfig> toReceivers = new HashSet<>();
            for (SlaConfigMessage receiver : slaConfigMessageSet) {
                String receiverConfigStr = receiver.getConfig();
                ReceiverConfig receiverConfig = JSONUtils.parseObject(receiverConfigStr, ReceiverConfig.class);
                toReceivers.add(receiverConfig);
            }

            SlaNotificationResultRecord record = wecomBotSender.sendMsg(toReceivers, subject, message);

            if (record.getStatus().equals(false)) {
                record.setMessage(record.getMessage());
                result.setStatus(false);
            }
            records.add(record);
        }
        result.setRecords(records);
        return result;
    }

    @Override
    public String getConfigSenderJson() {
        // notify config item
        List<PluginParams> paramsList = new ArrayList<>();
        ObjectMapper mapper = new ObjectMapper();
        mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
        String result = null;
        try {
            result = mapper.writeValueAsString(paramsList);
        } catch (JsonProcessingException e) {
            log.error("json parse error : {}", e.getMessage(), e);
        }
        return result;
    }

    @Override
    public String getConfigJson() {
        // sla create notify config item
        List<PluginParams> paramsList = new ArrayList<>();
        InputParam webhook = InputParam.newBuilder("webhook", "webhook")
                .addValidate(Validate.newBuilder().setRequired(true).build())
                .build();
        paramsList.add(webhook);
        ObjectMapper mapper = new ObjectMapper();
        mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
        String result = null;
        try {
            result = mapper.writeValueAsString(paramsList);
        } catch (JsonProcessingException e) {
            log.error("json parse error : {}", e.getMessage(), e);
        }
        return result;
    }
}
