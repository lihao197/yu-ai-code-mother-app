package com.lcp.yuaicodemother.constants;

public interface AppConstant {

    /**
     * 精选应用的优先级
     */
    Integer GOOD_APP_PRIORITY = 99;

    /**
     * 普通应用的优先级
     */
    Integer NORMAL_APP_PRIORITY = 0;

    /**
     * 分页查询时，用户端每页最多返回的数量
     */
    int MAX_PAGE_SIZE = 20;

    String CODE_GENERATE_ROOT_DIR= System.getProperty("user.dir") + "/tmp/code_output";

    String CODE_DEPLOY_ROOT_DIR= System.getProperty("user.dir") + "/tmp/code_deploy";

    String CODE_DEPLOY_HOST = "http://localhost";
}
