package com.data.woodpecker.vo;

import lombok.Data;

import java.io.Serializable;
import java.util.Collections;
import java.util.List;

/**
 * 通用分页结果，替代 MyBatis-Plus 的 IPage（本项目为纯 MyBatis，不引入 MyBatis-Plus）。
 *
 * @param <T> 记录类型
 */
@Data
public class PageResult<T> implements Serializable {

    private static final long serialVersionUID = -1L;

    /** 总记录数 */
    private long total;

    /** 当前页记录 */
    private List<T> records;

    /** 页码（从 1 开始） */
    private int pageNumber;

    /** 每页大小 */
    private int pageSize;

    public PageResult() {
        this.records = Collections.emptyList();
    }

    public PageResult(long total, List<T> records, int pageNumber, int pageSize) {
        this.total = total;
        this.records = records == null ? Collections.emptyList() : records;
        this.pageNumber = pageNumber;
        this.pageSize = pageSize;
    }

    public static <T> PageResult<T> of(long total, List<T> records, int pageNumber, int pageSize) {
        return new PageResult<>(total, records, pageNumber, pageSize);
    }
}
