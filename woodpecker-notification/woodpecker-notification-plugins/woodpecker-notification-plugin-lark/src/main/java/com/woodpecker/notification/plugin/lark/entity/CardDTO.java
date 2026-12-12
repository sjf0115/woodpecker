package com.woodpecker.notification.plugin.lark.entity;

import com.woodpecker.notification.plugin.lark.entity.card.*;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public abstract class CardDTO {

    private HeaderDTO header;

    private List<ElementDTO> elements;

    public CardDTO() {
    }

    public CardDTO(String headerContent, String headerColor, List<MessageDTO> messageList) {
        TitleDTO title = new TitleDTO(headerContent, "plain_text");
        this.header = new HeaderDTO(headerColor,title);

        List<ElementDTO> elementsDtoList = new ArrayList<>();
        for (MessageDTO messageDTO : messageList) {
            TextDTO textDTO = new TextDTO("**" + messageDTO.getTitle() + "：**\n" + messageDTO.getContent(), "lark_md");
            elementsDtoList.add(new ElementDTO(textDTO, "div"));

        }
        this.elements = elementsDtoList;

    }

}
