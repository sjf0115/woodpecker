package com.woodpecker.notification.plugins.lark.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * 飞书群卡片。
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class GroupCardDTO extends CardDTO {

    public GroupCardDTO() {
        super();
    }

    public GroupCardDTO(String headerContent, String headerColor, List<MessageDTO> messageList) {
        super(headerContent, headerColor, messageList);
    }

}
