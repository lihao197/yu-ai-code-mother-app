package com.lcp.yuaicodemother.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.lcp.yuaicodemother.exception.ErrorCode;
import com.lcp.yuaicodemother.exception.ThrowUtils;
import com.lcp.yuaicodemother.mapper.LcpAppMapper;
import com.lcp.yuaicodemother.model.dto.app.AppQueryRequest;
import com.lcp.yuaicodemother.model.entity.App;
import com.lcp.yuaicodemother.model.entity.User;
import com.lcp.yuaicodemother.model.vo.AppVO;
import com.lcp.yuaicodemother.model.vo.UserVO;
import com.lcp.yuaicodemother.service.AppService;
import com.lcp.yuaicodemother.service.UserService;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 应用 服务层实现。
 *
 * @author lcp
 */
@Service
public class AppServiceImpl extends ServiceImpl<LcpAppMapper, App> implements AppService {

    @Resource
    private UserService userService;

    @Override
    public AppVO getAppVO(App app) {
        if (app == null) {
            return null;
        }
        AppVO appVO = new AppVO();
        BeanUtils.copyProperties(app, appVO);
        Long userId = app.getUserId();
        if (userId != null) {
            User user = userService.getById(userId);
            if (user != null) {
                appVO.setUser(userService.getUserVO(user));
            }
        }
        return appVO;
    }

    @Override
    public List<AppVO> getAppVOList(UserVO userVO, List<App> appList){
        if (CollUtil.isEmpty(appList) || userVO == null) {
            return new ArrayList<>();
        }
        return appList.stream().map(app -> {
            AppVO appVO = getAppVO(app);
            appVO.setUser(userVO);
            return appVO;
        }).collect(Collectors.toList());
    }

    @Override
    public List<AppVO> getAppVOList(List<App> appList) {
        if (CollUtil.isEmpty(appList)) {
            return new ArrayList<>();
        }
        // 为了获取应用对应的创建用户信息，避免每个用户信息的查询都要单独请求一次数据库查询
        // 这里使用批量查询
        Set<Long> userIds = appList.stream()
                .map(App::getUserId)
                .collect(Collectors.toSet());
        Map<Long, UserVO> userIdUserListMap = userService.listByIds(userIds).stream()
                .collect(Collectors.toMap(User::getId, userService::getUserVO));
        return appList.stream().map(app -> {
            AppVO appVO = new AppVO();
            BeanUtils.copyProperties(app, appVO);
            Long userId = app.getUserId();
            User user = null;
            if (userId != null && userIdUserListMap.containsKey(userId)) {
                appVO.setUser(userIdUserListMap.get(userId));
            }
            return appVO;
        }).collect(Collectors.toList());
    }

    @Override
    public QueryWrapper getQueryWrapper(AppQueryRequest appQueryRequest) {
        ThrowUtils.throwIf(appQueryRequest == null, ErrorCode.PARAMS_ERROR, "请求参数为空");
        return QueryWrapper.create()
                .eq("id", appQueryRequest.getId(), appQueryRequest.getId() != null)
                .like("appName", appQueryRequest.getAppName(), StrUtil.isNotBlank(appQueryRequest.getAppName()))
                .like("cover", appQueryRequest.getCover(), StrUtil.isNotBlank(appQueryRequest.getCover()))
                .like("initPrompt", appQueryRequest.getInitPrompt(), StrUtil.isNotBlank(appQueryRequest.getInitPrompt()))
                .eq("codeGenType", appQueryRequest.getCodeGenType(), StrUtil.isNotBlank(appQueryRequest.getCodeGenType()))
                .eq("deployKey", appQueryRequest.getDeployKey(), StrUtil.isNotBlank(appQueryRequest.getDeployKey()))
                .eq("priority", appQueryRequest.getPriority(), appQueryRequest.getPriority() != null)
                .eq("userId", appQueryRequest.getUserId(), appQueryRequest.getUserId() != null)
                .orderBy(appQueryRequest.getSortField(), "ascend".equals(appQueryRequest.getSortOrder()));
    }
}
