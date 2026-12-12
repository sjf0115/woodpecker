package com.woodpecker.notification.plugin.lark.entity.card;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ElementDTO {

    private TextDTO text;

    private String tag;
}
