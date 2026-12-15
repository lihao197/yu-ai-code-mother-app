package com.lcp.yuaicodemother.service;

import com.lcp.yuaicodemother.model.dto.app.AppQueryRequest;
import com.lcp.yuaicodemother.model.dto.app.AppVersionCompareRequest;
import com.lcp.yuaicodemother.model.dto.app.AppVersionRollbackRequest;
import com.lcp.yuaicodemother.model.entity.App;
import com.lcp.yuaicodemother.model.entity.User;
import com.lcp.yuaicodemother.model.vo.AppVO;
import com.lcp.yuaicodemother.model.vo.AppVersionCompareVO;
import com.lcp.yuaicodemother.model.vo.AppVersionRollbackVO;
import com.lcp.yuaicodemother.model.vo.UserVO;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.core.service.IService;
import reactor.core.publisher.Flux;

import java.util.List;

/**
 * 应用 服务层。
 *
 * @author lcp
 */
public interface AppService extends IService<App> {

    public Flux<String> chatToGen(String message, User loginUser, String appId);

    /**
     * 获取应用封装
     *
     * @param app 应用
     * @return 应用封装
     */
    AppVO getAppVO(App app);

    /**
     * 获取应用封装列表
     *
     * @param appList 应用列表
     * @return 应用封装列表
     */
    List<AppVO> getAppVOList(List<App> appList);

    List<AppVO> getAppVOList(UserVO userVO, List<App> appList);

    /**
     * 根据查询条件构建查询参数
     *
     * @param appQueryRequest 查询请求
     * @return 查询条件
     */
    QueryWrapper getQueryWrapper(AppQueryRequest appQueryRequest);

    String deployApp(User loginUser, Long appId);

    AppVersionCompareVO appVersionCompare(AppVersionCompareRequest versionCompareRequest);

    AppVersionRollbackVO appVersionRollback(AppVersionRollbackRequest versionRollbackRequest);

}

