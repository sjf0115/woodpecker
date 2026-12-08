package com.data.woodpecker.controller;

import com.data.woodpecker.service.WorkSpaceService;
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
 * 工作空间控制器。
 * 标注 @RefreshToken：方法返回原始 payload，由 RefreshTokenAop 统一包装为 ResultMap 并刷新 token。
 */
@RestController
@RequestMapping(value = WoodpeckerConstants.BASE_API_PATH + "/workspace", produces = MediaType.APPLICATION_JSON_VALUE)
@RefreshToken
public class WorkSpaceController {

    @Resource
    private WorkSpaceService workSpaceService;

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public Object createWorkSpace(@Valid @RequestBody WorkSpaceCreate workSpaceCreate) {
        return workSpaceService.create(workSpaceCreate.getName());
    }

    @PutMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public Object updateWorkSpace(@Valid @RequestBody WorkSpaceUpdate workSpaceUpdate) {
        return workSpaceService.update(workSpaceUpdate.getId(), workSpaceUpdate.getName()) > 0;
    }

    @DeleteMapping(value = "/{id}")
    public Object deleteWorkSpace(@PathVariable Long id) {
        return workSpaceService.deleteById(id);
    }

    @GetMapping(value = "/list")
    public Object listByUserId() {
        return workSpaceService.listByUserId();
    }

    @PostMapping(value = "/inviteUser", consumes = MediaType.APPLICATION_JSON_VALUE)
    public Object inviteUserIntoWorkspace(@Valid @RequestBody InviteUser inviteUser) {
        return workSpaceService.inviteUserIntoWorkspace(
                inviteUser.getUsername(), inviteUser.getEmail(), inviteUser.getWorkspaceId());
    }

    @DeleteMapping(value = "/removeUser", consumes = MediaType.APPLICATION_JSON_VALUE)
    public Object removeUser(@Valid @RequestBody RemoveUser removeUser) {
        return workSpaceService.removeUser(removeUser.getUserId(), removeUser.getWorkspaceId());
    }

    @GetMapping(value = "/userPage")
    public Object listUserByWorkspaceId(@RequestParam("workspaceId") Long workspaceId,
                                        @RequestParam("pageNumber") Integer pageNumber,
                                        @RequestParam("pageSize") Integer pageSize) {
        return workSpaceService.listUserByWorkspaceId(workspaceId, pageNumber, pageSize);
    }

    @Data
    public static class WorkSpaceCreate {
        @NotBlank(message = "工作空间名称不能为空")
        private String name;
    }

    @Data
    public static class WorkSpaceUpdate {
        @NotNull(message = "工作空间ID不能为空")
        private Long id;
        @NotBlank(message = "工作空间名称不能为空")
        private String name;
    }

    @Data
    public static class InviteUser {
        @NotBlank(message = "用户名不能为空")
        private String username;
        private String email;
        @NotNull(message = "工作空间ID不能为空")
        private Long workspaceId;
    }

    @Data
    public static class RemoveUser {
        @NotNull(message = "用户ID不能为空")
        private Long userId;
        @NotNull(message = "工作空间ID不能为空")
        private Long workspaceId;
    }
}
