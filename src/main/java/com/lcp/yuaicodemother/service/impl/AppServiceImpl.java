package com.lcp.yuaicodemother.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import com.lcp.yuaicodemother.constants.AppConstant;
import com.lcp.yuaicodemother.core.AiCodeGeneratorFacade;
import com.lcp.yuaicodemother.exception.BusinessException;
import com.lcp.yuaicodemother.exception.ErrorCode;
import com.lcp.yuaicodemother.exception.ThrowUtils;
import com.lcp.yuaicodemother.mapper.LcpAppMapper;
import com.lcp.yuaicodemother.model.dto.app.AppQueryRequest;
import com.lcp.yuaicodemother.model.dto.app.AppVersionCompareRequest;
import com.lcp.yuaicodemother.model.dto.app.AppVersionRollbackRequest;
import com.lcp.yuaicodemother.model.entity.App;
import com.lcp.yuaicodemother.model.entity.User;
import com.lcp.yuaicodemother.model.enums.CodeGenTypeEnum;
import com.lcp.yuaicodemother.model.vo.AppVO;
import com.lcp.yuaicodemother.model.vo.AppVersionCompareVO;
import com.lcp.yuaicodemother.model.vo.AppVersionRollbackVO;
import com.lcp.yuaicodemother.model.vo.UserVO;
import com.lcp.yuaicodemother.service.AppService;
import com.lcp.yuaicodemother.service.UserService;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.io.File;
import java.time.LocalDateTime;
import java.util.*;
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

    @Resource
    private AiCodeGeneratorFacade aiCodeGeneratorFacade;

    public Flux<String> chatToGen(String message, User loginUser, String appId) {
        // 校验参数
        ThrowUtils.throwIf(StrUtil.isBlank(appId), ErrorCode.PARAMS_ERROR, "appId不能为空");
        // 查询app信息
        App app = this.getById(appId);
        // 非创建者本人无法聊天
        ThrowUtils.throwIf(!Objects.equals(app.getUserId(), loginUser.getId()), ErrorCode.PARAMS_ERROR, "非创建者本人无权限访问");
        // AI生成代码
        CodeGenTypeEnum codeGenTypeEnum = CodeGenTypeEnum.getEnumByValue(app.getCodeGenType());
        ThrowUtils.throwIf(null == codeGenTypeEnum, ErrorCode.PARAMS_ERROR, appId + " CodeGenTypeEnum 为空");
        return aiCodeGeneratorFacade.generateAndSaveCodeStream(message, codeGenTypeEnum, app);
    }

    @Override
    public AppVO getAppVO(App app) {
        if (app == null) {
            return null;
        }
        AppVO appVO = new AppVO();
        BeanUtils.copyProperties(app, appVO);
        appVO.setTags(StrUtil.splitTrim(app.getTags(), ','));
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
            appVO.setTags(StrUtil.splitTrim(app.getTags(), ','));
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
            appVO.setTags(StrUtil.splitTrim(app.getTags(), ','));
            Long userId = app.getUserId();
            if (userId != null && userIdUserListMap.containsKey(userId)) {
                appVO.setUser(userIdUserListMap.get(userId));
            }
            return appVO;
        }).collect(Collectors.toList());
    }

    @Override
    public QueryWrapper getQueryWrapper(AppQueryRequest appQueryRequest) {
        ThrowUtils.throwIf(appQueryRequest == null, ErrorCode.PARAMS_ERROR, "请求参数为空");
        List<String> tags = StrUtil.splitTrim(appQueryRequest.getTag(), ",");

        QueryWrapper queryWrapper = QueryWrapper.create()
                .eq("id", appQueryRequest.getId(), appQueryRequest.getId() != null)
                .like("appName", appQueryRequest.getAppName(), StrUtil.isNotBlank(appQueryRequest.getAppName()))
                .like("cover", appQueryRequest.getCover(), StrUtil.isNotBlank(appQueryRequest.getCover()))
                .like("initPrompt", appQueryRequest.getInitPrompt(), StrUtil.isNotBlank(appQueryRequest.getInitPrompt()))
                .eq("codeGenType", appQueryRequest.getCodeGenType(), StrUtil.isNotBlank(appQueryRequest.getCodeGenType()))
                .eq("deployKey", appQueryRequest.getDeployKey(), StrUtil.isNotBlank(appQueryRequest.getDeployKey()))
                .eq("priority", appQueryRequest.getPriority(), appQueryRequest.getPriority() != null)
                .eq("userId", appQueryRequest.getUserId(), appQueryRequest.getUserId() != null)
                .orderBy(appQueryRequest.getSortField(), "ascend".equals(appQueryRequest.getSortOrder()));

        if (CollUtil.isNotEmpty(tags)) {
            for (String tag : tags) {
                queryWrapper.and("FIND_IN_SET(?, tags) > 0", tag);
            }
        }
        return queryWrapper;

    }

    @Override
    public String deployApp(User loginUser, Long appId) {
        // 校验参数
        ThrowUtils.throwIf(appId == null || appId <= 0,ErrorCode.PARAMS_ERROR, "appId不能为空");
        ThrowUtils.throwIf(loginUser == null, ErrorCode.PARAMS_ERROR, "用户信息不能为空");
        // 获取deployKey,为空则生成一个 6 位的deployKey
        App app = this.getById(appId);
        ThrowUtils.throwIf(app == null, ErrorCode.PARAMS_ERROR, "应用不存在");
        String deployKey = StrUtil.isBlank(app.getDeployKey()) ? RandomUtil.randomString(6) : app.getDeployKey();
        // 非本人无权限部署应用
        ThrowUtils.throwIf(!app.getUserId().equals(loginUser.getId()), ErrorCode.NOT_AUTH_ERROR, "无权限部署应用");

        // 根据生成类型，获取到初始生成目录
        String codeGenType = app.getCodeGenType();
        String sourceDirName = codeGenType + "_" + appId;
        String sourceDirPath = AppConstant.CODE_GENERATE_ROOT_DIR + File.separator + sourceDirName;
        Integer currentVersion = app.getCurrentVersion();
        if (currentVersion != null && currentVersion > 0) {
            sourceDirPath = sourceDirPath + File.separator + "V" + currentVersion;
        }
        File sourceDir = new File(sourceDirPath);
        // 判断目录是否存在 是否为目录
        ThrowUtils.throwIf(!FileUtil.exist(sourceDir) || !FileUtil.isDirectory(sourceDir), ErrorCode.PARAMS_ERROR, "应用源码不存在");
        // 复制文件夹到部署目录下
        String targetDirPath = AppConstant.CODE_DEPLOY_ROOT_DIR + File.separator + deployKey;
        try{
            File targetDir = new File(AppConstant.CODE_DEPLOY_ROOT_DIR, deployKey);
            FileUtil.clean(targetDir);
            // 创建目标文件夹
            FileUtil.mkdir(targetDir);
            FileUtil.copyContent(sourceDir, targetDir, true);
        } catch (Exception e) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "部署应用失败：" + e.getMessage());
        }

        // 更新表中部署key 部署时间
        App updateApp = new App();
        updateApp.setId(appId);
        updateApp.setDeployKey(deployKey);
        updateApp.setDeployedTime(LocalDateTime.now());
        this.updateById(updateApp);
        // 生成可访问的路径并返回
        return String.format("%s/%s",AppConstant.CODE_DEPLOY_HOST, deployKey);
    }

    private static final List<String> TARGET_FILE_NAMES = List.of("index.html", "script.js", "style.css");

    /**
     * 对比不同版本的app文件内容
     * @param compareRequest
     * @return
     */
    @Override
    public AppVersionCompareVO appVersionCompare(AppVersionCompareRequest compareRequest) {
        AppVersionCompareVO appVersionCompareVO = new AppVersionCompareVO();
        long appId = compareRequest.getAppId();
        App app = this.getById(appId);
        String dirPath = FileUtil.file(
                AppConstant.CODE_GENERATE_ROOT_DIR, app.getCodeGenType() + "_" + appId
        ).getPath();

        // 两个版本，各一行搞定
        appVersionCompareVO.setContent1(loadVersionContent(dirPath, compareRequest.getVersion1()));
        appVersionCompareVO.setContent2(loadVersionContent(dirPath, compareRequest.getVersion2()));
        return appVersionCompareVO;
    }

    @Override
    public AppVersionRollbackVO appVersionRollback(AppVersionRollbackRequest rollbackRequest) {
        Long appId = rollbackRequest.getAppId();
        // 更新数据库当前版本号
        App app = this.getById(appId);
        ThrowUtils.throwIf(null == app || null == app.getId(), ErrorCode.SYSTEM_ERROR, "应用不存在");
        app.setCurrentVersion(rollbackRequest.getRollbackVersion());
        this.updateById(app);
        // 读取旧版本文件
        AppVersionRollbackVO rollbackVO = new AppVersionRollbackVO();
        rollbackVO.setCurrentVersion(rollbackRequest.getRollbackVersion());
        String dirPath = FileUtil.file(
                AppConstant.CODE_GENERATE_ROOT_DIR, app.getCodeGenType() + "_" + appId
        ).getPath();
        rollbackVO.setRollbackVersionContent(loadVersionContent(dirPath, rollbackRequest.getRollbackVersion()));

        return rollbackVO;
    }

    /**
     * 获取指定版本的文件内容
     * @param dirPath
     * @param version
     * @return
     */
    private String loadVersionContent(String dirPath, Integer version) {
        File versionDir = FileUtil.file(dirPath, "V" + version);
        // isDirectory 本身对不存在的文件返回 false，不必再额外 exist 判断
        ThrowUtils.throwIf(!FileUtil.isDirectory(versionDir),
                ErrorCode.PARAMS_ERROR, "V" + version + "版本应用源码不存在");

        return TARGET_FILE_NAMES.stream()
                .map(name -> FileUtil.file(versionDir, name))
                .filter(FileUtil::exist)
                .map(FileUtil::readUtf8String)
                .collect(Collectors.joining());
    }
}
