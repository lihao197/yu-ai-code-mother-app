package org.lcp.practice.yuaicodemother.service.impl;

import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import jakarta.servlet.http.HttpServletRequest;
import org.lcp.practice.yuaicodemother.constants.UserConstants;
import org.lcp.practice.yuaicodemother.exception.BusinessException;
import org.lcp.practice.yuaicodemother.exception.ErrorCode;
import org.lcp.practice.yuaicodemother.exception.ThrowUtils;
import org.lcp.practice.yuaicodemother.model.dto.UserQueryRequest;
import org.lcp.practice.yuaicodemother.model.entity.User;
import org.lcp.practice.yuaicodemother.mapper.LcpUserMapper;
import org.lcp.practice.yuaicodemother.model.enums.UserRoleEnum;
import org.lcp.practice.yuaicodemother.model.vo.LoginUserVO;
import org.lcp.practice.yuaicodemother.model.vo.UserVO;
import org.lcp.practice.yuaicodemother.service.UserService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.DigestUtils;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.Collectors;


import static org.lcp.practice.yuaicodemother.exception.ThrowUtils.throwIf;

/**
 * 用户 服务层实现。
 *
 * @author lcp
 */
@Service
public class UserServiceImpl extends ServiceImpl<LcpUserMapper, User>  implements UserService{


    @Override
    public long userRegister(String userAccount, String userPassword, String checkPassword) {
        // 1. 校验参数
        throwIf(userAccount.length()<4, ErrorCode.NOT_AUTH_ERROR, "用户账号长度不能小于4");
        throwIf(StrUtil.hasBlank(userAccount, userPassword, checkPassword), ErrorCode.NOT_AUTH_ERROR, "参数不能为空");
        throwIf(!userPassword.endsWith(checkPassword), ErrorCode.NOT_AUTH_ERROR, "两次输入的密码不一致");
        // 2. 检查用户是否存在
        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq("userAccount", userAccount);
        long count = this.mapper.selectCountByQuery(queryWrapper);
        throwIf(count>0, ErrorCode.NOT_AUTH_ERROR, "用户已存在");

        // 3. 加密密码
        String encriptPassword = getEncriptPassword(userPassword);
        User user = new User();
        user.setUserAccount(userAccount);
        user.setUserPassword(encriptPassword);
        user.setUserName("nobody");
        user.setUserRole(UserRoleEnum.USER.getValue());
        // 4.创建用户，存入数据库
        boolean saveResult = this.save(user);
        throwIf(!saveResult, ErrorCode.OPERATION_ERROR, "注册失败，数据库异常");

        // 主键回传，插入数据库后，user对象的主键id也会用数据库中的ID覆盖。
        return user.getId();
    }

    @Override
    public String getEncriptPassword(String password){
        // 盐值加密
        final String SALT = "lcp456";
        return DigestUtils.md5DigestAsHex((password + SALT).getBytes(StandardCharsets.UTF_8));
    }

    @Override
    public LoginUserVO getLoginUserVO(User user) {
        if(user ==null){
            return null;
        }
        LoginUserVO loginUserVO = new LoginUserVO();
        BeanUtils.copyProperties(user, loginUserVO);
        return loginUserVO;

    }

    @Override
    public LoginUserVO userLogin(String userAccount, String userPassword, HttpServletRequest request) {
        // 校验参数
        throwIf(StrUtil.hasBlank(userAccount, userPassword), ErrorCode.PARAMS_ERROR, "用户名或密码不能为空");
        throwIf(userAccount.length()<4, ErrorCode.NOT_AUTH_ERROR, "用户账号长度不能小于4");
        // 加密
        String encriptPassword = getEncriptPassword(userPassword);
        // 查看用户是否存在
        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq("userAccount", userAccount);
        queryWrapper.eq("userPassword", encriptPassword);
        queryWrapper.eq("isDelete", 0);
        User user = this.mapper.selectOneByQuery(queryWrapper);
        throwIf(user == null, ErrorCode.PARAMS_ERROR, "用户不存在或密码错误");
        // 记录用户登录态
        // 获取request中的Session存储，然后设置一个属性，user。即给当前的session开辟了一个存储数据的地方。
        request.getSession().setAttribute(UserConstants.USER_LOGIN_STATE,user);
        return this.getLoginUserVO(user);
    }

    @Override
    public User getLoginUser(HttpServletRequest request) {
        // 判断用户是否登录
        User userObj = (User) request.getSession().getAttribute(UserConstants.USER_LOGIN_STATE);
        throwIf(userObj == null || userObj.getId() == null, ErrorCode.NOT_LOGIN_ERROR, "用户未登录");
        // 从数据库查询当前用户信息
        User currentUser = this.getById(userObj.getId());
        throwIf(currentUser == null, ErrorCode.NOT_LOGIN_ERROR, "用户不存在");
        return currentUser;
    }

    @Override
    public boolean userLogout(HttpServletRequest request) {
        // 判断用户是否登录
        User userObj = (User) request.getSession().getAttribute(UserConstants.USER_LOGIN_STATE);
        throwIf(userObj == null || userObj.getId() == null, ErrorCode.OPERATION_ERROR, "用户未登录");
        // 移除Session中的登录态
        request.getSession().removeAttribute(UserConstants.USER_LOGIN_STATE);
        return true;
    }

    @Override
    public UserVO getUserVO(User user) {
        UserVO userVO = new UserVO();
        BeanUtils.copyProperties(user, userVO);
        return userVO;
    }

    @Override
    public List<UserVO> getUserVOList(List<User> userList) {
        if(CollectionUtils.isEmpty(userList)){
            return ListUtil.empty();
        }
        return userList.stream().map(this::getUserVO).collect(Collectors.toList());
    }

    @Override
    public QueryWrapper getQueryWrapper(UserQueryRequest userQueryRequest) {
        ThrowUtils.throwIf(null == userQueryRequest, ErrorCode.PARAMS_ERROR);
        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq("isDelete", 0);
        /*if(!StrUtil.isBlank(userQueryRequest.getUserName())){
            queryWrapper.eq("userName",userQueryRequest.getUserName());
        }
        if(!StrUtil.isBlank(userQueryRequest.getUserAccount())){
            queryWrapper.eq("userAccount",userQueryRequest.getUserAccount());
        }
        if(!StrUtil.isBlank(userQueryRequest.getUserRole())){
            queryWrapper.eq("userRole",userQueryRequest.getUserRole());
        }
        if(!ObjectUtil.isEmpty(userQueryRequest.getId())){
            queryWrapper.eq("id",userQueryRequest.getId());
        }*/
        // 假设你引入了 org.apache.commons.lang3.StringUtils
        return QueryWrapper.create()
                // 只有当 id 不为 null 时才拼接
                .eq( "id", userQueryRequest.getId(), userQueryRequest.getId() != null)
                // 只有当 userRole 不为空字符串且不为 null 时才拼接
                .eq("userRole", userQueryRequest.getUserRole(), StrUtil.isNotBlank(userQueryRequest.getUserRole()))
                // 只有当 userAccount 有实际文本时才拼接
                .like("userAccount", userQueryRequest.getUserAccount(),StrUtil.isNotBlank(userQueryRequest.getUserAccount()))
                .like("userName", userQueryRequest.getUserName(), StrUtil.isNotBlank(userQueryRequest.getUserName()))
                .orderBy(userQueryRequest.getSortField(), "ascend".equals(userQueryRequest.getSortOrder()));
    }


}
