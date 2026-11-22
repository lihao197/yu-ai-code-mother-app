package org.lcp.practice.yuaicodemother.common;

import lombok.Data;

/**
 * 请求封装类
 */
@Data
public class PageRequest {
    /**
     * 页码
     */
    private int pageNum = 1;

    private int pageSize = 10;

    /**
     * 排序字段
     */
    private String sortField;

    /**
     * 排序顺序
     */
    private String sortOrder = "descend";
}
