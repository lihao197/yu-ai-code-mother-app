package org.lcp.practice.yuaicodemother.model.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * dto是业务之间传递数据的对象
 */
@Data
public class UserLoginRequest implements Serializable {

    private static final long serialVersionUID = 3191241716373120793L;

    /**
     * 账号
     */
    private String userAccount;

    /**
     * 密码
     */
    private String userPassword;
}
