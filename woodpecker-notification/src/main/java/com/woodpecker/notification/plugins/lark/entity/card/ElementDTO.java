package com.woodpecker.notification.plugins.lark.entity.card;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 飞书卡片元素。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ElementDTO {

    private TextDTO text;

    private String tag;
}
