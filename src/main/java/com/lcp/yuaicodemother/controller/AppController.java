package com.lcp.yuaicodemother.controller;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.lcp.yuaicodemother.annotation.AuthCheck;
import com.lcp.yuaicodemother.common.BaseResponse;
import com.lcp.yuaicodemother.common.DeleteRequest;
import com.lcp.yuaicodemother.common.ResultUtils;
import com.lcp.yuaicodemother.constants.AppConstant;
import com.lcp.yuaicodemother.constants.UserConstants;
import com.lcp.yuaicodemother.exception.BusinessException;
import com.lcp.yuaicodemother.exception.ErrorCode;
import com.lcp.yuaicodemother.exception.ThrowUtils;
import com.lcp.yuaicodemother.model.dto.app.*;
import com.lcp.yuaicodemother.model.entity.App;
import com.lcp.yuaicodemother.model.entity.User;
import com.lcp.yuaicodemother.model.enums.CodeGenTypeEnum;
import com.lcp.yuaicodemother.model.vo.AppVO;
import com.lcp.yuaicodemother.model.vo.AppVersionCompareVO;
import com.lcp.yuaicodemother.model.vo.AppVersionRollbackVO;
import com.lcp.yuaicodemother.service.AppService;
import com.lcp.yuaicodemother.service.UserService;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 应用 控制层。
 *
 * @author lcp
 */
@RestController
@RequestMapping("/app")
public class AppController {

    @Resource
    private AppService appService;

    @Resource
    private UserService userService;

    /**
     * 处理代码生成的聊天请求，使用Server-Sent Events(SSE)返回流式响应
     *
     * @param appId 应用ID，用于标识当前对话的应用
     * @param message 用户输入的消息内容
     * @param request HTTP请求对象，用于获取登录用户信息
     * @return 返回一个Flux<String>流，用于流式输出生成的代码
     */
    @GetMapping(value = "/chat/gen/code", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ServerSentEvent<String>> chatGen(@RequestParam Long appId, @RequestParam(required = false) String message, HttpServletRequest request) {
        // 校验参数
        ThrowUtils.throwIf(StrUtil.isBlank(message), ErrorCode.PARAMS_ERROR,"message 不能是空的哦~");
        ThrowUtils.throwIf(null == appId || appId <= 0, ErrorCode.PARAMS_ERROR,"appId 不能为空");
        // 获取登录用户
        User loginUser = userService.getLoginUser(request);
        Flux<String> stringFlux = appService.chatToGen(message, loginUser, String.valueOf(appId));
        // 防止前端获取时，丢失空格内容，这里进行封装
        return stringFlux
                .map(chunk -> {
            Map<String,String> wrapper = Map.of("d",chunk);
            String jsonStr = JSONUtil.toJsonStr(wrapper);
            return ServerSentEvent
                    .<String>builder()
                    .data(jsonStr)
                    .build();
                })
                //  这里新增一个done事件，来区分正常结束和异常中断，给前端做区分。
                // concatWith 拼接一个事件
                .concatWith(Mono.just(
                        // 发送结束事件
                        ServerSentEvent.<String>builder()
                                .event("done")
                                .data("")
                                .build()));
    }

    @GetMapping(value = "/test-sse", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> testSse() {
        return Flux.just("Hello ", "World ", "From ", "cURL!")
                .delayElements(Duration.ofSeconds(1)); // 每秒吐一个词，模拟大模型
    }

    /**
     * 创建应用（须填写 initPrompt）
     */
    @PostMapping("/add")
    public BaseResponse<Long> addApp(@RequestBody AppAddRequest appAddRequest, HttpServletRequest request) {
        ThrowUtils.throwIf(appAddRequest == null, ErrorCode.PARAMS_ERROR);
        String initPrompt = appAddRequest.getInitPrompt();
        ThrowUtils.throwIf(StrUtil.isBlank(initPrompt), ErrorCode.PARAMS_ERROR, "initPrompt 不能为空");
        User loginUser = userService.getLoginUser(request);
        App app = new App();
        app.setInitPrompt(initPrompt);
        app.setAppName(initPrompt.substring(0, Math.min(initPrompt.length(), 12)));
        app.setUserId(loginUser.getId());
        app.setCodeGenType(CodeGenTypeEnum.MULTI_FILE.getValue());
        app.setLatestVersion(0);
        app.setCurrentVersion(0);
        boolean result = appService.save(app);
        ThrowUtils.throwIf(!result, ErrorCode.OPERATION_ERROR);
        return ResultUtils.success(app.getId());
    }

    /**
     * 根据 id 修改自己的应用（目前只支持修改应用名称）
     */
    @PostMapping("/update")
    public BaseResponse<Boolean> updateApp(@RequestBody AppUpdateRequest appUpdateRequest, HttpServletRequest request) {
        if (appUpdateRequest == null || appUpdateRequest.getId() == null || appUpdateRequest.getId() <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        ThrowUtils.throwIf(StrUtil.isBlank(appUpdateRequest.getAppName()), ErrorCode.PARAMS_ERROR, "应用名称不能为空");
        User loginUser = userService.getLoginUser(request);
        long id = appUpdateRequest.getId();
        App oldApp = appService.getById(id);
        ThrowUtils.throwIf(oldApp == null, ErrorCode.NOT_FOUND_ERROR);
        if (!oldApp.getUserId().equals(loginUser.getId())) {
            throw new BusinessException(ErrorCode.NOT_AUTH_ERROR, "无权限修改他人应用");
        }
        App app = new App();
        app.setId(id);
        app.setAppName(appUpdateRequest.getAppName());
        app.setEditTime(LocalDateTime.now());
        app.setTags(String.join(",", appUpdateRequest.getTags()));
        boolean result = appService.updateById(app);
        ThrowUtils.throwIf(!result, ErrorCode.OPERATION_ERROR);
        return ResultUtils.success(true);
    }

    /**
     * 根据 id 删除自己的应用
     */
    @PostMapping("/delete")
    public BaseResponse<Boolean> deleteApp(@RequestBody DeleteRequest deleteRequest, HttpServletRequest request) {
        if (deleteRequest == null || deleteRequest.getId() == null || deleteRequest.getId() <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        User loginUser = userService.getLoginUser(request);
        long id = deleteRequest.getId();
        App oldApp = appService.getById(id);
        ThrowUtils.throwIf(oldApp == null, ErrorCode.NOT_FOUND_ERROR);
        if (!oldApp.getUserId().equals(loginUser.getId())) {
            throw new BusinessException(ErrorCode.NOT_AUTH_ERROR, "无权限删除他人应用");
        }
        boolean result = appService.removeById(id);
        return ResultUtils.success(result);
    }

    /**
     * 根据 id 查看应用详情
     */
    @GetMapping("/get/vo")
    public BaseResponse<AppVO> getAppVOById(long id) {
        ThrowUtils.throwIf(id <= 0, ErrorCode.PARAMS_ERROR);
        App app = appService.getById(id);
        ThrowUtils.throwIf(app == null, ErrorCode.NOT_FOUND_ERROR);
        return ResultUtils.success(appService.getAppVO(app));
    }

    /**
     * 分页查询自己的应用列表（支持根据名称查询，每页最多 20 个）
     */
    @PostMapping("/my/list/page/vo")
    public BaseResponse<Page<AppVO>> listMyAppVOByPage(@RequestBody AppQueryRequest appQueryRequest, HttpServletRequest request) {
        ThrowUtils.throwIf(appQueryRequest == null, ErrorCode.PARAMS_ERROR);
        User loginUser = userService.getLoginUser(request);
        long pageSize = appQueryRequest.getPageSize();
        ThrowUtils.throwIf(pageSize > AppConstant.MAX_PAGE_SIZE, ErrorCode.PARAMS_ERROR, "每页最多查询 20 个应用");
        long pageNum = appQueryRequest.getPageNum();
        // 只允许用户查询自己创建的应用
        appQueryRequest.setUserId(loginUser.getId());
        QueryWrapper queryWrapper = appService.getQueryWrapper(appQueryRequest);
        Page<App> appPage = appService.page(Page.of(pageNum, pageSize), queryWrapper);
        Page<AppVO> appVOPage = new Page<>(pageNum, pageSize, appPage.getTotalRow());
        List<AppVO> appVOList = appService.getAppVOList(userService.getUserVO(loginUser), appPage.getRecords());
        appVOPage.setRecords(appVOList);
        return ResultUtils.success(appVOPage);
    }

    @PostMapping("/get/tags")
    public BaseResponse<List<String>> getAllAppTags() {
        List<App> appList = appService.list();
        // 需要保证tag字符串前后都有逗号做分割
        List<String> tagList = appList.stream()
                .map(App::getTags)
                .filter(StrUtil::isNotBlank)
                // .flatMap(tags -> Arrays.stream(tags.split(",")))
                .flatMap(tags -> StrUtil.splitTrim(tags, ',', '，').stream())
                .map(String::trim)
                .filter(StrUtil::isNotBlank)
                .distinct() // 可选：全局去重
                .toList();
        return ResultUtils.success(tagList);
    }

    /**
     * 分页查询精选的应用列表（支持根据名称查询，每页最多 20 个）
     */
    @PostMapping("/good/list/page/vo")
    public BaseResponse<Page<AppVO>> listGoodAppVOByPage(@RequestBody AppQueryRequest appQueryRequest) {
        ThrowUtils.throwIf(appQueryRequest == null, ErrorCode.PARAMS_ERROR);
        long pageSize = appQueryRequest.getPageSize();
        ThrowUtils.throwIf(pageSize > AppConstant.MAX_PAGE_SIZE, ErrorCode.PARAMS_ERROR, "每页最多查询 20 个应用");
        long pageNum = appQueryRequest.getPageNum();
        appQueryRequest.setPriority(AppConstant.GOOD_APP_PRIORITY);
        QueryWrapper queryWrapper = appService.getQueryWrapper(appQueryRequest);
        Page<App> appPage = appService.page(Page.of(pageNum, pageSize), queryWrapper);
        Page<AppVO> appVOPage = new Page<>(pageNum, pageSize, appPage.getTotalRow());
        List<AppVO> appVOList = appService.getAppVOList(appPage.getRecords());
        appVOPage.setRecords(appVOList);
        return ResultUtils.success(appVOPage);
    }

    /**
     * 管理员根据 id 删除任意应用
     */
    @PostMapping("/admin/delete")
    @AuthCheck(mustRole = UserConstants.ADMIN_ROLE)
    public BaseResponse<Boolean> deleteAppByAdmin(@RequestBody DeleteRequest deleteRequest) {
        if (deleteRequest == null || deleteRequest.getId() == null || deleteRequest.getId() <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        long id = deleteRequest.getId();
        App oldApp = appService.getById(id);
        ThrowUtils.throwIf(oldApp == null, ErrorCode.NOT_FOUND_ERROR);
        boolean result = appService.removeById(id);
        return ResultUtils.success(result);
    }

    /**
     * 管理员根据 id 更新任意应用（支持更新应用名称、应用封面、优先级）
     */
    @PostMapping("/admin/update")
    @AuthCheck(mustRole = UserConstants.ADMIN_ROLE)
    public BaseResponse<Boolean> updateAppByAdmin(@RequestBody AppAdminUpdateRequest appAdminUpdateRequest) {
        if (appAdminUpdateRequest == null || appAdminUpdateRequest.getId() == null || appAdminUpdateRequest.getId() <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        long id = appAdminUpdateRequest.getId();
        App oldApp = appService.getById(id);
        ThrowUtils.throwIf(oldApp == null, ErrorCode.NOT_FOUND_ERROR);
        App app = new App();
        BeanUtil.copyProperties(appAdminUpdateRequest, app);
        app.setTags(String.join(",", appAdminUpdateRequest.getTags()));
        app.setEditTime(LocalDateTime.now());
        boolean result = appService.updateById(app);
        ThrowUtils.throwIf(!result, ErrorCode.OPERATION_ERROR);
        return ResultUtils.success(true);
    }

    /**
     * 管理员分页查询应用列表（支持根据除时间外的任何字段查询，每页数量不限）
     */
    @PostMapping("/admin/list/page/vo")
    @AuthCheck(mustRole = UserConstants.ADMIN_ROLE)
    public BaseResponse<Page<AppVO>> listAppVOByPageByAdmin(@RequestBody AppQueryRequest appQueryRequest) {
        ThrowUtils.throwIf(appQueryRequest == null, ErrorCode.PARAMS_ERROR);
        long pageNum = appQueryRequest.getPageNum();
        long pageSize = appQueryRequest.getPageSize();
        QueryWrapper queryWrapper = appService.getQueryWrapper(appQueryRequest);
        Page<App> appPage = appService.page(Page.of(pageNum, pageSize), queryWrapper);
        Page<AppVO> appVOPage = new Page<>(pageNum, pageSize, appPage.getTotalRow());
        List<AppVO> appVOList = appService.getAppVOList(appPage.getRecords());
        appVOPage.setRecords(appVOList);
        return ResultUtils.success(appVOPage);
    }

    /**
     * 管理员根据 id 查看应用详情
     */
    @GetMapping("/admin/get/vo")
    @AuthCheck(mustRole = UserConstants.ADMIN_ROLE)
    public BaseResponse<AppVO> getAppVOByIdByAdmin(long id) {
        ThrowUtils.throwIf(id <= 0, ErrorCode.PARAMS_ERROR);
        App app = appService.getById(id);
        ThrowUtils.throwIf(app == null, ErrorCode.NOT_FOUND_ERROR);
        return ResultUtils.success(appService.getAppVO(app));
    }

    @PostMapping("/deploy")
    public BaseResponse<?> deployApp(@RequestBody AppDeployRequest appDeployRequest, HttpServletRequest request) {
        // 校验参数
        ThrowUtils.throwIf(appDeployRequest == null || appDeployRequest.getAppId() == null, ErrorCode.PARAMS_ERROR, "参数不能为空");
        User loginUser = userService.getLoginUser(request);
        String deployPath = appService.deployApp(loginUser,appDeployRequest.getAppId());
        return ResultUtils.success(deployPath);
    }

    @PostMapping("/version/compare")
    public BaseResponse<AppVersionCompareVO> appVersionCompare(@RequestBody AppVersionCompareRequest compareRequest) {
        ThrowUtils.throwIf(compareRequest == null || compareRequest.getAppId() == null, ErrorCode.PARAMS_ERROR, "参数不能为空");
        AppVersionCompareVO appVersionCompareVO = appService.appVersionCompare(compareRequest);
        return ResultUtils.success(appVersionCompareVO);
    }

    @PostMapping("/version/rollback")
    public BaseResponse<AppVersionRollbackVO> appVersionRollback(@RequestBody AppVersionRollbackRequest rollbackRequest) {
        ThrowUtils.throwIf(rollbackRequest == null || rollbackRequest.getAppId() == null, ErrorCode.PARAMS_ERROR, "参数不能为空");
        AppVersionRollbackVO appVersionRollbackVO = appService.appVersionRollback(rollbackRequest);
        return ResultUtils.success(appVersionRollbackVO);
    }
}
