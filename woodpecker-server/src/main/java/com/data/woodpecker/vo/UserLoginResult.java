package com.data.woodpecker.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 登录/注册返回的用户信息（不含密码）。
 * 适配：username->userId，附展示名 userName 与超级管理员标记 admin。
 */
@Data
public class UserLoginResult implements Serializable {

    private static final long serialVersionUID = -1L;

    private Long id;

    /** 登录名 */
    private String userId;

    /** 展示名 */
    private String userName;

    private String email;

    private Boolean admin;
}
