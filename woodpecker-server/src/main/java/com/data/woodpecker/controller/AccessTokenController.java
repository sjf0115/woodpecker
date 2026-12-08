package com.data.woodpecker.controller;

import com.data.woodpecker.service.AccessTokenService;
import com.data.woodpecker.utils.ContextHolder;
import com.woodpecker.core.aop.RefreshToken;
import com.woodpecker.core.constant.WoodpeckerConstants;
import lombok.Data;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 访问令牌控制器。
 * 分页仅返回当前登录用户(ContextHolder)在指定 workspace 下的令牌。
 */
@RestController
@RequestMapping(value = WoodpeckerConstants.BASE_API_PATH + "/token", produces = MediaType.APPLICATION_JSON_VALUE)
@RefreshToken
public class AccessTokenController {

    @Resource
    private AccessTokenService accessTokenService;

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public Object createToken(@Valid @RequestBody TokenCreate tokenCreate) {
        return accessTokenService.create(tokenCreate.getWorkspaceId(), tokenCreate.getExpireTime());
    }

    @PutMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public Object updateToken(@Valid @RequestBody TokenUpdate tokenUpdate) {
        return accessTokenService.update(tokenUpdate.getId(), tokenUpdate.getWorkspaceId(), tokenUpdate.getExpireTime());
    }

    @DeleteMapping(value = "/{id}")
    public Object deleteToken(@PathVariable Long id) {
        return accessTokenService.deleteToken(id);
    }

    @GetMapping(value = "/page")
    public Object page(@RequestParam("workspaceId") Long workspaceId,
                       @RequestParam("pageNumber") Integer pageNumber,
                       @RequestParam("pageSize") Integer pageSize) {
        return accessTokenService.page(workspaceId, ContextHolder.getUserId(), pageNumber, pageSize);
    }

    @Data
    public static class TokenCreate {
        @NotNull(message = "工作空间ID不能为空")
        private Long workspaceId;
        @NotBlank(message = "过期时间不能为空")
        private String expireTime;
    }

    @Data
    public static class TokenUpdate {
        @NotNull(message = "令牌ID不能为空")
        private Long id;
        @NotNull(message = "工作空间ID不能为空")
        private Long workspaceId;
        @NotBlank(message = "过期时间不能为空")
        private String expireTime;
    }
}
