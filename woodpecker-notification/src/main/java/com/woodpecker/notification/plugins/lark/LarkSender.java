package com.woodpecker.notification.plugins.lark;

import com.google.common.collect.Lists;
import com.woodpecker.common.utils.HttpUtils;
import com.woodpecker.common.utils.JSONUtils;
import com.woodpecker.notification.api.entity.SlaNotificationResultRecord;
import com.woodpecker.notification.plugins.lark.entity.GroupCardDTO;
import com.woodpecker.notification.plugins.lark.entity.MessageDTO;
import com.woodpecker.notification.plugins.lark.entity.ReceiverConfig;
import com.woodpecker.notification.plugins.lark.util.ContentUtil;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 飞书发送器。
 */
@Slf4j
@EqualsAndHashCode
@Data
public class LarkSender {

    private String alarmTitle = "【数据质量告警】";

    private String alarmColor = "red";

    private String subjectKey = "摘要";

    private String messageKey = "详情";

    private String atAllKey = "请留意";

    public SlaNotificationResultRecord sendCardMsg(Set<ReceiverConfig> receiverSet, String subject, String message) {
        SlaNotificationResultRecord result = new SlaNotificationResultRecord();
        // if there is no receivers , no need to process
        if (CollectionUtils.isEmpty(receiverSet)) {
            return result;
        }
        Thread.currentThread().setContextClassLoader(getClass().getClassLoader());
        // send lark
        Set<ReceiverConfig> failToReceivers = new HashSet<>();
        for (ReceiverConfig receiverConfig : receiverSet) {
            try {
                List<MessageDTO> messageList = Lists.newArrayList(MessageDTO.routineBuilder(subjectKey, subject), MessageDTO.routineBuilder(messageKey, message));
                if (receiverConfig.getAtAll()) {
                    messageList.add(MessageDTO.atAllBuilder(atAllKey));
                }
                GroupCardDTO groupCardDTO = new GroupCardDTO(alarmTitle, alarmColor, messageList);
                Map<String, String> paramMap = ContentUtil.createParamMap(LarkConstants.MSG_TYPE, LarkConstants.DEFAULT_MSG_TYPE, LarkConstants.CARD, JSONUtils.toJsonString(groupCardDTO));
                HttpUtils.post(receiverConfig.getWebhook(), JSONUtils.toJsonString(paramMap), null);
            } catch (Exception e) {
                failToReceivers.add(receiverConfig);
                log.error("lark send error", e);
            }
        }

        if (!CollectionUtils.isEmpty(failToReceivers)) {
            String recordMessage = String.format("send to %s fail", String.join(",", failToReceivers.stream().map(ReceiverConfig::getGroupName).collect(Collectors.toList())));
            result.setStatus(false);
            result.setMessage(recordMessage);
        } else {
            result.setStatus(true);
        }

        return result;
    }
}
