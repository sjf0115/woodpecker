package com.data.woodpecker.controller;

import com.data.woodpecker.entity.User;
import com.data.woodpecker.service.UserService;
import com.data.woodpecker.utils.ContextHolder;
import com.data.woodpecker.vo.UserLoginResult;
import com.data.woodpecker.vo.UserVO;
import com.woodpecker.core.aop.RefreshToken;
import com.woodpecker.core.constant.WoodpeckerConstants;
import com.woodpecker.core.enums.Status;
import com.woodpecker.core.exception.WoodpeckerServerException;
import lombok.Data;
import org.springframework.beans.BeanUtils;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import java.util.ArrayList;
import java.util.List;

/**
 * 用户控制器（重写：session -> JWT + ContextHolder + ResultMap）。
 * 登录已迁移至 LoginController；此处提供当前用户、用户列表、创建/禁用、重置密码。
 * 标注 @RefreshToken：返回原始 payload，由 AOP 包装为 ResultMap 并刷新 token。
 */
@RestController
@RequestMapping(value = WoodpeckerConstants.BASE_API_PATH + "/user", produces = MediaType.APPLICATION_JSON_VALUE)
@RefreshToken
public class UserController {

    @Resource
    private UserService userService;

    /** 当前登录用户信息（不含密码） */
    @GetMapping(value = "/current")
    public Object current() {
        User user = ContextHolder.getUser();
        if (user == null) {
            throw new WoodpeckerServerException(Status.PLEASE_LOGIN);
        }
        UserLoginResult result = new UserLoginResult();
        BeanUtils.copyProperties(user, result);
        return result;
    }

    /** 用户列表（映射为 UserVO，剔除密码等敏感字段） */
    @GetMapping(value = "/list")
    public Object list() {
        List<User> users = userService.getAllUsers();
        List<UserVO> list = new ArrayList<>();
        if (users != null) {
            users.forEach(u -> {
                UserVO vo = new UserVO();
                BeanUtils.copyProperties(u, vo);
                list.add(vo);
            });
        }
        return list;
    }

    /** 创建用户（BCrypt 加密由 Service 处理） */
    @PostMapping(value = "/create", consumes = MediaType.APPLICATION_JSON_VALUE)
    public Object create(@Valid @RequestBody CreateUserRequest request) {
        User user = new User();
        user.setUserId(request.getUserId());
        user.setUserName(request.getUserName());
        user.setPassword(request.getPassword());
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        user.setAdmin(request.getAdmin());
        return userService.createUser(user, currentUserId());
    }

    /** 禁用用户（不能禁用当前登录用户） */
    @PutMapping(value = "/disable/{userId}")
    public Object disable(@PathVariable String userId) {
        User current = ContextHolder.getUser();
        if (current != null && userId.equals(current.getUserId())) {
            throw new WoodpeckerServerException("不能禁用当前登录用户");
        }
        return userService.disableUser(userId, currentUserId());
    }

    /** 重置密码（默认重置当前登录用户，可指定 id） */
    @PostMapping(value = "/resetPassword", consumes = MediaType.APPLICATION_JSON_VALUE)
    public Object resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        Long id = request.getId() != null ? request.getId() : ContextHolder.getUserId();
        return userService.resetPassword(id, request.getOldPassword(),
                request.getNewPassword(), request.getNewPasswordConfirm());
    }

    private String currentUserId() {
        User current = ContextHolder.getUser();
        return current == null ? null : current.getUserId();
    }

    @Data
    public static class CreateUserRequest {
        @NotBlank(message = "用户ID不能为空")
        private String userId;
        private String userName;
        @NotBlank(message = "密码不能为空")
        private String password;
        private String email;
        private String phone;
        private Boolean admin;
    }

    @Data
    public static class ResetPasswordRequest {
        private Long id;
        @NotBlank(message = "旧密码不能为空")
        private String oldPassword;
        @NotBlank(message = "新密码不能为空")
        private String newPassword;
        @NotBlank(message = "确认密码不能为空")
        private String newPasswordConfirm;
    }
}
