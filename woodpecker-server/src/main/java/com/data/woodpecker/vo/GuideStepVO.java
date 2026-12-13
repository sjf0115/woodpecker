package com.data.woodpecker.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 流程引导步骤 VO（对齐前端 GuideStep）。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class GuideStepVO implements Serializable {

    private static final long serialVersionUID = -1L;

    private Integer index;
    private String title;
    private String desc;
}
