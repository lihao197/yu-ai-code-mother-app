package com.lcp.yuaicodemother.model.dto.app;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
public class AppVersionRollbackRequest implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long appId;

    private Integer currentVersion;

    private Integer rollbackVersion;

    private String rollbackVersionContent;
}
