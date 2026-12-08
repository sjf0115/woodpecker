package com.data.woodpecker.service;

import com.data.woodpecker.entity.NotificationSender;
import com.data.woodpecker.mapper.NotificationReceiverMapper;
import com.data.woodpecker.mapper.NotificationSenderMapper;
import com.data.woodpecker.utils.ContextHolder;
import com.data.woodpecker.vo.PageResult;
import com.woodpecker.core.enums.Status;
import com.woodpecker.core.exception.WoodpeckerServerException;
import com.woodpecker.notification.api.spi.SlasHandlerPlugin;
import com.woodpecker.spi.PluginLoader;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

/**
 * 通知发送器(渠道配置)服务。按 workspace 隔离。
 * 删除发送器时级联删除其下所有接收器。渠道插件通过 woodpecker-spi 的 PluginLoader 动态加载。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationSenderService {

    private final NotificationSenderMapper senderMapper;
    private final NotificationReceiverMapper receiverMapper;

    public long create(Long workspaceId, String type, String name, String config) {
        if (senderMapper.selectByWorkspaceAndName(workspaceId, name) != null) {
            throw new WoodpeckerServerException(Status.SLA_SENDER_ALREADY_EXIST_ERROR, name);
        }
        Long currentUserId = ContextHolder.getUserId();
        LocalDateTime now = LocalDateTime.now();

        NotificationSender sender = new NotificationSender();
        sender.setWorkspaceId(workspaceId);
        sender.setType(type);
        sender.setName(name);
        sender.setConfig(config);
        sender.setCreateBy(currentUserId);
        sender.setCreateTime(now);
        sender.setUpdateBy(currentUserId);
        sender.setUpdateTime(now);
        if (senderMapper.insert(sender) <= 0) {
            log.info("create notification sender fail : {}", name);
            throw new WoodpeckerServerException(Status.CREATE_SLA_SENDER_ERROR, name);
        }
        return sender.getId();
    }

    public int update(Long id, Long workspaceId, String type, String name, String config) {
        NotificationSender sender = senderMapper.selectById(id);
        if (sender == null) {
            throw new WoodpeckerServerException(Status.SLA_SENDER_NOT_EXIST_ERROR, name);
        }
        NotificationSender exist = senderMapper.selectByWorkspaceAndName(workspaceId, name);
        if (exist != null && !exist.getId().equals(id)) {
            throw new WoodpeckerServerException(Status.SLA_SENDER_ALREADY_EXIST_ERROR, name);
        }
        sender.setType(type);
        sender.setName(name);
        sender.setConfig(config);
        sender.setUpdateBy(ContextHolder.getUserId());
        sender.setUpdateTime(LocalDateTime.now());
        if (senderMapper.updateById(sender) <= 0) {
            log.info("update notification sender fail : {}", name);
            throw new WoodpeckerServerException(Status.UPDATE_SLA_SENDER_ERROR, name);
        }
        return 1;
    }

    public NotificationSender getById(long id) {
        return senderMapper.selectById(id);
    }

    /**
     * 删除发送器并级联删除其下所有接收器。
     */
    @Transactional(rollbackFor = Exception.class)
    public int deleteById(long id) {
        NotificationSender sender = senderMapper.selectById(id);
        if (sender == null) {
            return 0;
        }
        receiverMapper.deleteBySenderId(id);
        return senderMapper.deleteById(id);
    }

    public PageResult<NotificationSender> senderPage(Long workspaceId, String searchVal, Integer pageNumber, Integer pageSize) {
        int pn = pageNumber == null || pageNumber < 1 ? 1 : pageNumber;
        int ps = pageSize == null || pageSize <= 0 ? 10 : pageSize;
        String keyword = (searchVal == null || searchVal.trim().isEmpty()) ? null : searchVal.trim();
        long total = senderMapper.countSenderPage(workspaceId, keyword);
        List<NotificationSender> records = senderMapper.senderPage(workspaceId, keyword, (pn - 1) * ps, ps);
        return PageResult.of(total, records, pn, ps);
    }

    /**
     * 列表查询：type 为空则返回该 workspace 全部发送器，否则按 type 过滤；searchVal 可选模糊匹配 name。
     */
    public List<NotificationSender> list(Long workspaceId, String type, String searchVal) {
        String keyword = (searchVal == null || searchVal.trim().isEmpty()) ? null : searchVal.trim();
        if (type == null || type.trim().isEmpty()) {
            return senderMapper.listByWorkspace(workspaceId);
        }
        return senderMapper.listByWorkspaceAndType(workspaceId, type, keyword);
    }

    /**
     * 支持的通知渠道插件类型集合(email/dingtalk/lark/wecombot)，供前端渠道下拉。
     */
    public Set<String> getSupportPlugin() {
        return PluginLoader.getPluginLoader(SlasHandlerPlugin.class).getSupportedPlugins();
    }

    /**
     * 获取指定渠道的发送器配置 JSON 模板，供前端动态渲染渠道表单。
     */
    public String getSenderConfigJson(String type) {
        return PluginLoader.getPluginLoader(SlasHandlerPlugin.class).getOrCreatePlugin(type).getConfigSenderJson();
    }
}
