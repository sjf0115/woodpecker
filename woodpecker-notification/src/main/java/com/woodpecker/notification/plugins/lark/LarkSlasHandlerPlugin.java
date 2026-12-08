package com.woodpecker.notification.plugins.lark;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.woodpecker.common.param.form.ParamsOptions;
import com.woodpecker.common.param.form.PluginParams;
import com.woodpecker.common.param.form.Validate;
import com.woodpecker.common.param.form.type.InputParam;
import com.woodpecker.common.param.form.type.RadioParam;
import com.woodpecker.common.utils.JSONUtils;
import com.woodpecker.notification.api.entity.*;
import com.woodpecker.notification.api.spi.SlasHandlerPlugin;
import com.woodpecker.notification.plugins.lark.entity.ReceiverConfig;
import lombok.extern.slf4j.Slf4j;

import java.util.*;
import java.util.stream.Collectors;

import static com.woodpecker.notification.api.constants.NotificationConstants.*;

/**
 * 飞书通知渠道插件。
 */
@Slf4j
public class LarkSlasHandlerPlugin implements SlasHandlerPlugin {

    /**
     * notify by Feishu
     * config里面不仅是邮箱途径，还会是飞书等途径，SlaSenderMessage就表示各个途径，然后Set<SlaConfigMessage>表示发送给A这批人，发送给B这批人的集合
     */
    @Override
    public SlaNotificationResult notify(SlaNotificationMessage slaNotificationMessage, Map<SlaSenderMessage, Set<SlaConfigMessage>> config) {
        Set<SlaSenderMessage> larkSenderSet = config.keySet().stream().filter(x -> "lark".equals(x.getType())).collect(Collectors.toSet());
        SlaNotificationResult result = new SlaNotificationResult();
        ArrayList<SlaNotificationResultRecord> records = new ArrayList<>();
        result.setStatus(true);
        String subject = slaNotificationMessage.getSubject();
        String message = slaNotificationMessage.getMessage();
        // 开始循环每个告警途径。
        for (SlaSenderMessage senderMessage : larkSenderSet) {
            LarkSender larkSender = new LarkSender();
            Set<SlaConfigMessage> slaConfigMessageSet = config.get(senderMessage);
            HashSet<ReceiverConfig> toReceivers = new HashSet<>();
            // 开始循环要发送给哪组人；把通知人放到同一个list里，后续统一告警出去。
            for (SlaConfigMessage receiver : slaConfigMessageSet) {
                String receiverConfigStr = receiver.getConfig();
                ReceiverConfig receiverConfig = JSONUtils.parseObject(receiverConfigStr, ReceiverConfig.class);
                toReceivers.add(receiverConfig);
            }

            SlaNotificationResultRecord record = larkSender.sendCardMsg(toReceivers, subject, message);
            if (record.getStatus().equals(false)) {
                record.setMessage(record.getMessage());
                result.setStatus(false);
            }
            records.add(record);
        }
        result.setRecords(records);
        return result;
    }

    /**
     * 告警途径，不变的配置，比如邮箱途径的服务器配置是不变的配置。
     */
    @Override
    public String getConfigSenderJson() {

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

        List<PluginParams> paramsList = new ArrayList<>();

        InputParam token = InputParam.newBuilder("webhook", "webhook")
                .setPlaceholder("Please provide the webhook url")
                .addValidate(Validate.newBuilder().setRequired(true).build())
                .build();

        RadioParam atAll = RadioParam.newBuilder("atAll", "@所有人")
                .addParamsOptions(new ParamsOptions(STRING_YES, STRING_TRUE, false))
                .addParamsOptions(new ParamsOptions(STRING_NO, STRING_FALSE, false))
                .setValue(STRING_FALSE)
                .addValidate(Validate.newBuilder().setRequired(true).build())
                .build();

        paramsList.add(token);
        paramsList.add(atAll);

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
