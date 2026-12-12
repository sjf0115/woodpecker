package com.woodpecker.notification.plugin.lark.entity.card;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class HeaderDTO {

    private String template;

    private TitleDTO title;
}
