package com.data.woodpecker.vo;

import lombok.Data;

/**
 * 通用下拉项（label/key）
 */
@Data
public class Item {

    public Item(String label, String key) {
        this.label = label;
        this.key = key;
    }

    private String label;

    private String key;
}
