package com.data.woodpecker.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 工作空间成员视图对象（不含密码等敏感字段）。
 * 字段适配：username->userId，并保留展示名 userName。
 */
@Data
public class UserVO implements Serializable {

    private static final long serialVersionUID = -1L;

    private Long id;

    /** 登录名 */
    private String userId;

    /** 展示名 */
    private String userName;

    private String email;

    private String phone;
}
