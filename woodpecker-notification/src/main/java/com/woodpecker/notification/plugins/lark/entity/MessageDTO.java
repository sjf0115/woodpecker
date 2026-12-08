package com.woodpecker.notification.plugins.lark.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 飞书消息体。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MessageDTO {

    private String title;

    private String content;

    public static MessageDTO atBuilder(String title, String userId) {
        return MessageDTO.builder().title(title).content("<at id=" + userId + "></at>").build();
    }

    public static MessageDTO atAllBuilder(String title) {
        return MessageDTO.builder().title(title).content("<at id=all></at>").build();
    }

    public static MessageDTO atListBuilder(String title, List<String> userIdList) {
        StringBuilder contentContent = new StringBuilder();
        userIdList.forEach(userId -> {
            contentContent.append("<at id=").append(userId).append("></at>");
        });
        return MessageDTO.builder().title(title).content(contentContent.toString()).build();
    }

    public static MessageDTO routineBuilder(String title, String content) {
        return MessageDTO.builder().title(title).content(content).build();
    }

}
