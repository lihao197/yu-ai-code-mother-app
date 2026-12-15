package com.lcp.yuaicodemother.model.dto.app;

import lombok.Data;

import java.io.Serializable;

@Data
public class AppVersionCompareRequest implements Serializable {

    private Long appId;

    private Integer version1;

    private Integer version2;

    private static final long serialVersionUID = 1L;
}
