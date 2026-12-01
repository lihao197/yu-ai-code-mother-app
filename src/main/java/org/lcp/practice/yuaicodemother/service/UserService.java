package org.lcp.practice.yuaicodemother.service;

import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.core.service.IService;
import jakarta.servlet.http.HttpServletRequest;
import org.lcp.practice.yuaicodemother.model.dto.UserQueryRequest;
import org.lcp.practice.yuaicodemother.model.entity.User;
import org.lcp.practice.yuaicodemother.model.vo.LoginUserVO;
import org.lcp.practice.yuaicodemother.model.vo.UserVO;

import java.util.List;

/**
 * 用户 服务层。
 *
 * @author lcp
 */
public interface UserService extends IService<User> {

    /**
     * 用户注册
     *
     * @param userAccount   用户账户
     * @param userPassword  用户密码
     * @param checkPassword 校验密码
     * @return 新用户 id
     */
    long userRegister(String userAccount, String userPassword, String checkPassword);

    /**
     * 加密后的密码
     * @param password
     * @return EncriptPassword
     */
    String getEncriptPassword(String password);

    /**
     * 获取脱敏的已登录用户的信息
     * @param user
     * @return LoginUserVO
     */
    LoginUserVO getLoginUserVO(User user);

    /**
     * 用户登录方法
     * @param userAccount
     * @param userPassword
     * @param request 该参数是用来
     * 用户登录成功后，需要在后端保存 Session 信息，要记录当前前端用户的SessionID，所对应的后端用户登录信息，所以需要更新Session。
     * @return LoginUserVO
     */
    LoginUserVO userLogin(String userAccount, String userPassword, HttpServletRequest request);

    /**
     * 获取当前登录用户
     * @param request
     * @return
     */
    User getLoginUser(HttpServletRequest request);

    boolean userLogout(HttpServletRequest request);

    /**
     * 获取脱敏后的用户信息
     * @param user
     * @return
     */
    UserVO getUserVO(User user);

    List<UserVO> getUserVOList(List<User> userList);

    /**
     * 根据查询条件构建查询参数
     * @param userQueryRequest
     * @return
     */
    QueryWrapper getQueryWrapper(UserQueryRequest userQueryRequest);
}
