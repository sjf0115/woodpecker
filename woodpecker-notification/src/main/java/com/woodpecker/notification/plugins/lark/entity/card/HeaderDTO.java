package com.woodpecker.notification.plugins.lark.entity.card;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 飞书卡片头部。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class HeaderDTO {

    private String template;

    private TitleDTO title;
}
