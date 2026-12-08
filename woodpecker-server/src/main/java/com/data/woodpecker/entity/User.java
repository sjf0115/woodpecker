package com.data.woodpecker.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class User {
    private Long id;
    private Integer status;
    /** 登录名(用户名) */
    private String userId;
    /** 展示名 */
    private String userName;
    /** 密码(BCrypt) */
    private String password;
    private String email;
    private String phone;
    /** 是否超级管理员 */
    private Boolean admin;
    private String creator;
    private String modifier;
    private LocalDateTime gmtCreate;
    private LocalDateTime gmtModified;
}
