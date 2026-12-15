package com.lcp.yuaicodemother.model.vo;

import lombok.Data;

import java.io.Serializable;

@Data
public class AppVersionRollbackVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long appId;

    private Integer currentVersion;

    private Integer rollbackVersion;

    private String rollbackVersionContent;
}
