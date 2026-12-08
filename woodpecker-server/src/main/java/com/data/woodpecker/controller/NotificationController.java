package com.data.woodpecker.controller;

import com.data.woodpecker.service.NotificationReceiverService;
import com.data.woodpecker.service.NotificationSenderService;
import com.woodpecker.core.aop.RefreshToken;
import com.woodpecker.core.constant.WoodpeckerConstants;
import com.woodpecker.notification.api.entity.SlaConfigMessage;
import com.woodpecker.notification.api.entity.SlaNotificationMessage;
import com.woodpecker.notification.api.entity.SlaSenderMessage;
import com.woodpecker.notification.core.client.NotificationClient;
import lombok.Data;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Map;
import java.util.Set;

/**
 * 通知配置控制器。保留 sender/receiver，按 workspace 隔离。
 * 提供：渠道插件支持列表、发送器/接收器配置 JSON 模板、sender/receiver CRUD、测试发送。
 * 返回原始对象（无全局响应包装），异常由 GlobalExceptionHandler 统一转 ResultMap。
 */
@RestController
@RequestMapping(value = WoodpeckerConstants.BASE_API_PATH + "/notification", produces = MediaType.APPLICATION_JSON_VALUE)
@RefreshToken
public class NotificationController {

    @Resource
    private NotificationSenderService senderService;

    @Resource
    private NotificationReceiverService receiverService;

    @Resource
    private NotificationClient notificationClient;

    // ==================== 插件 / 配置模板 ====================

    /** 支持的通知渠道类型集合(email/dingtalk/lark/wecombot) */
    @GetMapping(value = "/plugin/support")
    public Object supportPlugin() {
        return senderService.getSupportPlugin();
    }

    /** 指定渠道的发送器配置 JSON 模板 */
    @GetMapping(value = "/sender/config/{type}")
    public Object senderConfigJson(@PathVariable("type") String type) {
        return senderService.getSenderConfigJson(type);
    }

    /** 指定渠道的接收器配置 JSON 模板 */
    @GetMapping(value = "/receiver/config/{type}")
    public Object receiverConfigJson(@PathVariable("type") String type) {
        return receiverService.getReceiverConfigJson(type);
    }

    // ==================== 发送器 CRUD ====================

    @PostMapping(value = "/sender", consumes = MediaType.APPLICATION_JSON_VALUE)
    public Object createSender(@Valid @RequestBody SenderCreate senderCreate) {
        return senderService.create(senderCreate.getWorkspaceId(), senderCreate.getType(),
                senderCreate.getName(), senderCreate.getConfig());
    }

    @PutMapping(value = "/sender", consumes = MediaType.APPLICATION_JSON_VALUE)
    public Object updateSender(@Valid @RequestBody SenderUpdate senderUpdate) {
        return senderService.update(senderUpdate.getId(), senderUpdate.getWorkspaceId(), senderUpdate.getType(),
                senderUpdate.getName(), senderUpdate.getConfig()) > 0;
    }

    @DeleteMapping(value = "/sender/{id}")
    public Object deleteSender(@PathVariable("id") Long id) {
        return senderService.deleteById(id);
    }

    @GetMapping(value = "/sender/page")
    public Object senderPage(@RequestParam("workspaceId") Long workspaceId,
                             @RequestParam(value = "searchVal", required = false) String searchVal,
                             @RequestParam("pageNumber") Integer pageNumber,
                             @RequestParam("pageSize") Integer pageSize) {
        return senderService.senderPage(workspaceId, searchVal, pageNumber, pageSize);
    }

    @GetMapping(value = "/sender/list")
    public Object senderList(@RequestParam("workspaceId") Long workspaceId,
                             @RequestParam(value = "type", required = false) String type,
                             @RequestParam(value = "searchVal", required = false) String searchVal) {
        return senderService.list(workspaceId, type, searchVal);
    }

    // ==================== 接收器 CRUD ====================

    @PostMapping(value = "/receiver", consumes = MediaType.APPLICATION_JSON_VALUE)
    public Object createReceiver(@Valid @RequestBody ReceiverCreate receiverCreate) {
        return receiverService.create(receiverCreate.getWorkspaceId(), receiverCreate.getSenderId(),
                receiverCreate.getType(), receiverCreate.getConfig());
    }

    @PutMapping(value = "/receiver", consumes = MediaType.APPLICATION_JSON_VALUE)
    public Object updateReceiver(@Valid @RequestBody ReceiverUpdate receiverUpdate) {
        return receiverService.update(receiverUpdate.getId(), receiverUpdate.getSenderId(),
                receiverUpdate.getType(), receiverUpdate.getConfig()) > 0;
    }

    @DeleteMapping(value = "/receiver/{id}")
    public Object deleteReceiver(@PathVariable("id") Long id) {
        return receiverService.deleteById(id);
    }

    @GetMapping(value = "/receiver/page")
    public Object receiverPage(@RequestParam("workspaceId") Long workspaceId,
                               @RequestParam(value = "senderId", required = false) Long senderId,
                               @RequestParam("pageNumber") Integer pageNumber,
                               @RequestParam("pageSize") Integer pageSize) {
        return receiverService.receiverPage(workspaceId, senderId, pageNumber, pageSize);
    }

    @GetMapping(value = "/receiver/list/{senderId}")
    public Object receiverList(@PathVariable("senderId") Long senderId) {
        return receiverService.listBySenderId(senderId);
    }

    // ==================== 测试发送 ====================

    /**
     * 测试发送：组装指定 workspace 的全部通知配置并发送一条测试消息。
     * 若该 workspace 未配置任何 sender/receiver，NotificationManager 将抛出异常由全局处理器兜底。
     */
    @PostMapping(value = "/test", consumes = MediaType.APPLICATION_JSON_VALUE)
    public Object test(@Valid @RequestBody NotificationTest notificationTest) {
        Map<SlaSenderMessage, Set<SlaConfigMessage>> config =
                receiverService.getNotificationConfigByWorkspace(notificationTest.getWorkspaceId());
        SlaNotificationMessage message = new SlaNotificationMessage();
        message.setSubject(notificationTest.getSubject());
        message.setMessage(notificationTest.getContent());
        return notificationClient.notify(message, config);
    }

    // ==================== DTO ====================

    @Data
    public static class SenderCreate {
        @NotNull(message = "工作空间ID不能为空")
        private Long workspaceId;
        @NotBlank(message = "渠道类型不能为空")
        private String type;
        @NotBlank(message = "发送器名称不能为空")
        private String name;
        private String config;
    }

    @Data
    public static class SenderUpdate {
        @NotNull(message = "发送器ID不能为空")
        private Long id;
        @NotNull(message = "工作空间ID不能为空")
        private Long workspaceId;
        @NotBlank(message = "渠道类型不能为空")
        private String type;
        @NotBlank(message = "发送器名称不能为空")
        private String name;
        private String config;
    }

    @Data
    public static class ReceiverCreate {
        @NotNull(message = "工作空间ID不能为空")
        private Long workspaceId;
        @NotNull(message = "发送器ID不能为空")
        private Long senderId;
        private String type;
        private String config;
    }

    @Data
    public static class ReceiverUpdate {
        @NotNull(message = "接收器ID不能为空")
        private Long id;
        private Long senderId;
        private String type;
        private String config;
    }

    @Data
    public static class NotificationTest {
        @NotNull(message = "工作空间ID不能为空")
        private Long workspaceId;
        private String subject;
        private String content;
    }
}
