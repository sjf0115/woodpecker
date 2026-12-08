package com.woodpecker.notification.plugins.wecombot;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.woodpecker.common.utils.HttpUtils;
import com.woodpecker.common.utils.JSONUtils;
import com.woodpecker.common.utils.StringUtils;
import com.woodpecker.notification.api.entity.SlaNotificationResultRecord;
import com.woodpecker.notification.plugins.wecombot.entity.ReceiverConfig;
import com.woodpecker.notification.plugins.wecombot.entity.WecomBotRes;
import com.woodpecker.notification.plugins.wecombot.utils.ContentUtil;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * 企业微信机器人发送器。
 */
@Slf4j
@EqualsAndHashCode
@Data
public class WecomBotSender {

    public SlaNotificationResultRecord sendMsg(Set<ReceiverConfig> receiverSet, String subject, String message) {
        SlaNotificationResultRecord result = new SlaNotificationResultRecord();
        // if there is no receivers && no receiversCc, no need to process
        if (CollectionUtils.isEmpty(receiverSet)) {
            return result;
        }
        receiverSet.removeIf(receiver -> StringUtils.isEmpty(receiver.getWebhook()));
        Thread.currentThread().setContextClassLoader(getClass().getClassLoader());
        // send msg
        Set<String> failToReceivers = new HashSet<>();
        for (ReceiverConfig receiver : receiverSet) {
            try {
                String markdownMessage = getMarkdownMessage(subject, message);
                Map<String, Object> paramMap = ContentUtil.createParamMap(WecomBotConstants.MSG_TYPE, WecomBotConstants.MARKDOWN, WecomBotConstants.MARKDOWN, ContentUtil.createParamMap(WecomBotConstants.CONTENT, markdownMessage));
                String res = HttpUtils.post(receiver.getWebhook(), JSONUtils.toJsonString(paramMap), null);
                WecomBotRes wecomBotRes = WecomBotRes.parseFromJson(res);
                if (!wecomBotRes.success()) {
                    failToReceivers.add(receiver.getWebhook());
                    log.info("wecomBot sender error, please check config! webhook: {} , param: {}, res: {}", receiver, JSONUtils.toJsonString(paramMap), res);
                }
            } catch (Exception e) {
                failToReceivers.add(receiver.getWebhook());
                log.error("wecomBot send error", e);
            }
        }

        if (!CollectionUtils.isEmpty(failToReceivers)) {
            String recordMessage = String.format("send to %s fail", String.join(",", failToReceivers));
            result.setStatus(false);
            result.setMessage(recordMessage);
        } else {
            result.setStatus(true);
        }
        return result;
    }

    private String getMarkdownMessage(String subject, String content) {
        StringBuilder contents = new StringBuilder(100);
        if (StringUtils.isNotEmpty(subject)) {
            contents.append(WecomBotConstants.FIRST_TITLE_START).append(subject).append(WecomBotConstants.END);
        }
        if (StringUtils.isNotEmpty(content)) {
            ArrayNode list = JSONUtils.parseArray(content);
            for (JsonNode jsonNode : list) {
                String nodeMessage = jsonNode.toString().replace("\"", "");
                if (nodeMessage.startsWith("Task Execution Record") || nodeMessage.startsWith("任务执行记录")) {
                    String formatMessage = String.format("%s : [%s](%s)", nodeMessage.substring(0, nodeMessage.indexOf(" : ")), nodeMessage.substring(nodeMessage.indexOf(":") + 2), nodeMessage.substring(nodeMessage.indexOf(":") + 2));
                    contents.append(WecomBotConstants.QUOTE_START).append(formatMessage).append(WecomBotConstants.END);
                } else {
                    contents.append(WecomBotConstants.QUOTE_START).append(nodeMessage).append(WecomBotConstants.END);
                }
            }
        }
        return contents.toString();
    }
}
