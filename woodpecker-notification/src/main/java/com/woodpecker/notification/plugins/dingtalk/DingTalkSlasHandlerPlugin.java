package com.woodpecker.notification.plugins.dingtalk;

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
import com.woodpecker.notification.plugins.dingtalk.entity.ReceiverConfig;
import lombok.extern.slf4j.Slf4j;

import java.util.*;
import java.util.stream.Collectors;

import static com.woodpecker.notification.api.constants.NotificationConstants.*;

/**
 * 钉钉通知渠道插件。
 */
@Slf4j
public class DingTalkSlasHandlerPlugin implements SlasHandlerPlugin {

    @Override
    public SlaNotificationResult notify(SlaNotificationMessage slaNotificationMessage, Map<SlaSenderMessage, Set<SlaConfigMessage>> config) {
        Set<SlaSenderMessage> dingTalkSenderSet = config.keySet().stream().filter(x -> "dingtalk".equals(x.getType())).collect(Collectors.toSet());
        SlaNotificationResult result = new SlaNotificationResult();
        ArrayList<SlaNotificationResultRecord> records = new ArrayList<>();
        result.setStatus(true);
        String subject = slaNotificationMessage.getSubject();
        String message = slaNotificationMessage.getMessage();
        for (SlaSenderMessage senderMessage : dingTalkSenderSet) {
            DingTalkSender dingTalkSender = new DingTalkSender();
            Set<SlaConfigMessage> slaConfigMessageSet = config.get(senderMessage);
            HashSet<ReceiverConfig> toReceivers = new HashSet<>();
            for (SlaConfigMessage receiver : slaConfigMessageSet) {
                String receiverConfigStr = receiver.getConfig();
                ReceiverConfig receiverConfig = JSONUtils.parseObject(receiverConfigStr, ReceiverConfig.class);
                toReceivers.add(receiverConfig);
            }

            SlaNotificationResultRecord record = dingTalkSender.sendCardMsg(toReceivers, subject, message);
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
        InputParam webHook = InputParam.newBuilder("webhook", "webhook")
                .addValidate(Validate.newBuilder().setRequired(true).build())
                .build();
        InputParam keyWord = InputParam.newBuilder("keyWord", "keyWord")
                .addValidate(Validate.newBuilder().setRequired(false).build())
                .build();
        InputParam secret = InputParam.newBuilder("secret", "secret")
                .addValidate(Validate.newBuilder().setRequired(false).build())
                .build();
        InputParam atMobiles = InputParam.newBuilder("atMobiles", "atMobiles")
                .addValidate(Validate.newBuilder().setRequired(false).build())
                .build();
        InputParam atDingtalkIds = InputParam.newBuilder("atDingtalkIds", "atDingtalkIds")
                .addValidate(Validate.newBuilder().setRequired(false).build())
                .build();
        RadioParam isAtAll = RadioParam.newBuilder("isAtAll", "isAtAll")
                .addParamsOptions(new ParamsOptions(STRING_YES, STRING_TRUE, false))
                .addParamsOptions(new ParamsOptions(STRING_NO, STRING_FALSE, false))
                .setValue(STRING_FALSE)
                .addValidate(Validate.newBuilder().setRequired(true).build())
                .build();

        paramsList.add(webHook);
        paramsList.add(secret);
        paramsList.add(keyWord);
        paramsList.add(atMobiles);
        paramsList.add(atDingtalkIds);
        paramsList.add(isAtAll);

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
