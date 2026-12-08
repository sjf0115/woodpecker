package com.data.woodpecker.service;

import com.data.woodpecker.entity.NotificationReceiver;
import com.data.woodpecker.entity.NotificationSender;
import com.data.woodpecker.mapper.NotificationReceiverMapper;
import com.data.woodpecker.mapper.NotificationSenderMapper;
import com.data.woodpecker.utils.ContextHolder;
import com.data.woodpecker.vo.PageResult;
import com.woodpecker.core.enums.Status;
import com.woodpecker.core.exception.WoodpeckerServerException;
import com.woodpecker.notification.api.entity.SlaConfigMessage;
import com.woodpecker.notification.api.entity.SlaSenderMessage;
import com.woodpecker.notification.api.spi.SlasHandlerPlugin;
import com.woodpecker.spi.PluginLoader;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 通知接收器(收件人配置)服务。按 workspace 隔离。
 * 接收器绑定到某个发送器(senderId)。核心方法 getNotificationConfigByWorkspace 组装
 * Map&lt;发送渠道, 该渠道下收件人配置集合&gt;，供 CompareEngine(Task12) 与测试发送交给 NotificationClient.notify()。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationReceiverService {

    private final NotificationReceiverMapper receiverMapper;
    private final NotificationSenderMapper senderMapper;

    public long create(Long workspaceId, Long senderId, String type, String config) {
        NotificationSender sender = senderMapper.selectById(senderId);
        if (sender == null) {
            throw new WoodpeckerServerException(Status.SLA_SENDER_NOT_EXIST_ERROR, String.valueOf(senderId));
        }
        Long currentUserId = ContextHolder.getUserId();
        LocalDateTime now = LocalDateTime.now();

        NotificationReceiver receiver = new NotificationReceiver();
        receiver.setWorkspaceId(workspaceId);
        receiver.setSenderId(senderId);
        receiver.setType(type != null && !type.trim().isEmpty() ? type : sender.getType());
        receiver.setConfig(config);
        receiver.setCreateBy(currentUserId);
        receiver.setCreateTime(now);
        receiver.setUpdateBy(currentUserId);
        receiver.setUpdateTime(now);
        if (receiverMapper.insert(receiver) <= 0) {
            log.info("create notification receiver fail, senderId : {}", senderId);
            throw new WoodpeckerServerException(Status.CREATE_SLA_RECEIVER_ERROR, String.valueOf(senderId));
        }
        return receiver.getId();
    }

    public int update(Long id, Long senderId, String type, String config) {
        NotificationReceiver receiver = receiverMapper.selectById(id);
        if (receiver == null) {
            throw new WoodpeckerServerException(Status.SLA_RECEIVER_NOT_EXIST_ERROR, String.valueOf(id));
        }
        if (senderId != null) {
            NotificationSender sender = senderMapper.selectById(senderId);
            if (sender == null) {
                throw new WoodpeckerServerException(Status.SLA_SENDER_NOT_EXIST_ERROR, String.valueOf(senderId));
            }
            receiver.setSenderId(senderId);
        }
        if (type != null && !type.trim().isEmpty()) {
            receiver.setType(type);
        }
        receiver.setConfig(config);
        receiver.setUpdateBy(ContextHolder.getUserId());
        receiver.setUpdateTime(LocalDateTime.now());
        if (receiverMapper.updateById(receiver) <= 0) {
            log.info("update notification receiver fail : {}", id);
            throw new WoodpeckerServerException(Status.UPDATE_SLA_RECEIVER_ERROR, String.valueOf(id));
        }
        return 1;
    }

    public NotificationReceiver getById(long id) {
        return receiverMapper.selectById(id);
    }

    public int deleteById(long id) {
        if (receiverMapper.selectById(id) == null) {
            return 0;
        }
        return receiverMapper.deleteById(id);
    }

    public PageResult<NotificationReceiver> receiverPage(Long workspaceId, Long senderId, Integer pageNumber, Integer pageSize) {
        int pn = pageNumber == null || pageNumber < 1 ? 1 : pageNumber;
        int ps = pageSize == null || pageSize <= 0 ? 10 : pageSize;
        long total = receiverMapper.countReceiverPage(workspaceId, senderId);
        List<NotificationReceiver> records = receiverMapper.receiverPage(workspaceId, senderId, (pn - 1) * ps, ps);
        return PageResult.of(total, records, pn, ps);
    }

    public List<NotificationReceiver> listBySenderId(Long senderId) {
        return receiverMapper.listBySenderId(senderId);
    }

    /**
     * 获取指定渠道的接收器配置 JSON 模板，供前端动态渲染收件人表单。
     */
    public String getReceiverConfigJson(String type) {
        return PluginLoader.getPluginLoader(SlasHandlerPlugin.class).getOrCreatePlugin(type).getConfigJson();
    }

    /**
     * 组装指定 workspace 的通知配置：Map&lt;发送渠道, 该渠道下的收件人配置集合&gt;。
     * 供 CompareEngine(Task12) 与测试发送使用，最终交给 NotificationClient.notify()。
     * 遍历该 workspace 全部接收器，按 senderId 归并到对应发送渠道；发送器不存在则跳过。
     */
    public Map<SlaSenderMessage, Set<SlaConfigMessage>> getNotificationConfigByWorkspace(Long workspaceId) {
        Map<SlaSenderMessage, Set<SlaConfigMessage>> result = new HashMap<>();
        List<NotificationReceiver> receivers = receiverMapper.listByWorkspace(workspaceId);
        if (receivers == null || receivers.isEmpty()) {
            return result;
        }
        // senderId -> SlaSenderMessage 缓存，避免重复查询发送器
        Map<Long, SlaSenderMessage> senderCache = new HashMap<>();
        for (NotificationReceiver receiver : receivers) {
            Long senderId = receiver.getSenderId();
            if (senderId == null) {
                continue;
            }
            SlaSenderMessage senderMessage = senderCache.get(senderId);
            if (senderMessage == null) {
                NotificationSender sender = senderMapper.selectById(senderId);
                if (sender == null) {
                    log.warn("notification receiver {} reference missing sender {}", receiver.getId(), senderId);
                    continue;
                }
                senderMessage = toSenderMessage(sender);
                senderCache.put(senderId, senderMessage);
            }
            SlaConfigMessage configMessage = new SlaConfigMessage();
            configMessage.setId(receiver.getId());
            configMessage.setType(receiver.getType() != null ? receiver.getType() : senderMessage.getType());
            configMessage.setConfig(receiver.getConfig());
            result.computeIfAbsent(senderMessage, k -> new HashSet<>()).add(configMessage);
        }
        return result;
    }

    private SlaSenderMessage toSenderMessage(NotificationSender sender) {
        SlaSenderMessage message = new SlaSenderMessage();
        message.setId(sender.getId());
        message.setWorkspaceId(sender.getWorkspaceId());
        message.setType(sender.getType());
        message.setName(sender.getName());
        message.setConfig(sender.getConfig());
        return message;
    }
}
