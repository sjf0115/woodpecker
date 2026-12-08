package com.woodpecker.notification.plugins.lark.entity.card;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 飞书卡片文本。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TextDTO {

    private String content;

    private String tag;
}
