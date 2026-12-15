package com.lcp.yuaicodemother.model.dto.app;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class AppUpdateRequest implements Serializable {

    /**
     * id
     */
    private Long id;

    /**
     * 应用名称
     */
    private String appName;

    private List<String> tags;

    private static final long serialVersionUID = 1L;
}
