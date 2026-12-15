package com.lcp.yuaicodemother.model.vo;

import lombok.Data;

import java.io.Serializable;

@Data
public class AppVersionCompareVO implements Serializable {

    private long appId;

    private String version1;

    private String version2;

    private String content1;

    private String content2;

    private static final long serialVersionUID = 1L;
}
