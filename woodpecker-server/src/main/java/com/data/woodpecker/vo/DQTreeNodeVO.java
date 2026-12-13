package com.data.woodpecker.vo;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 数据源树节点 VO（对齐前端 DQTreeNode）。
 */
@Data
public class DQTreeNodeVO implements Serializable {

    private static final long serialVersionUID = -1L;

    private String id;
    private String label;
    /** datasource / database / table / category */
    private String type;
    private Integer count;
    private List<DQTreeNodeVO> children;
}
