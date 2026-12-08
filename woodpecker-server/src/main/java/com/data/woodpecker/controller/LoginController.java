package com.data.woodpecker.controller;

import com.data.woodpecker.annotation.AuthIgnore;
import com.data.woodpecker.entity.User;
import com.data.woodpecker.service.UserService;
import com.woodpecker.core.constant.WoodpeckerConstants;
import com.woodpecker.core.entity.ResultMap;
import com.woodpecker.core.utils.TokenManager;
import lombok.Data;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import java.util.HashMap;
import java.util.Map;

/**
 * 登录/注册控制器（去验证码）。
 * 标注 @AuthIgnore 由拦截器放行；登录成功返回 ResultMap(带 JWT token)。
 */
@RestController
@RequestMapping(value = WoodpeckerConstants.BASE_API_PATH)
public class LoginController {

    @Resource
    private UserService userService;

    @Resource
    private TokenManager tokenManager;

    @AuthIgnore
    @PostMapping(value = "/login", consumes = MediaType.APPLICATION_JSON_VALUE)
    public Object login(@Valid @RequestBody UserLogin userLogin) {
        return new ResultMap(tokenManager)
                .successWithToken(userLogin.getUserId(), userLogin.getPassword())
                .payload(userService.login(userLogin.getUserId(), userLogin.getPassword()));
    }

    @AuthIgnore
    @PostMapping(value = "/register", consumes = MediaType.APPLICATION_JSON_VALUE)
    public Object register(@Valid @RequestBody UserRegister userRegister) {
        User user = new User();
        user.setUserId(userRegister.getUserId());
        user.setUserName(userRegister.getUserName());
        user.setPassword(userRegister.getPassword());
        user.setEmail(userRegister.getEmail());
        user.setPhone(userRegister.getPhone());

        Map<String, Object> result = new HashMap<>();
        result.put("result", userService.register(user));
        return new ResultMap().success().payload(result);
    }

    @Data
    public static class UserLogin {
        @NotBlank(message = "用户ID不能为空")
        private String userId;
        @NotBlank(message = "密码不能为空")
        private String password;
    }

    @Data
    public static class UserRegister {
        @NotBlank(message = "用户ID不能为空")
        private String userId;
        private String userName;
        @NotBlank(message = "密码不能为空")
        private String password;
        private String email;
        private String phone;
    }
}
