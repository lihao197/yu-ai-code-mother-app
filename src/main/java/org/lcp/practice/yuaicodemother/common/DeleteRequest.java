package org.lcp.practice.yuaicodemother.common;

import lombok.Data;

import java.io.Serializable;

/**
 * 删除请求封装类
 */
@Data
public class DeleteRequest implements Serializable {

    private Long id;

    private static final long serialVersionUID = 1L;
}
