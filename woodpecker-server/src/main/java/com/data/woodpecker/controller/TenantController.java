package com.data.woodpecker.controller;

import com.data.woodpecker.entity.Tenant;
import com.data.woodpecker.service.TenantService;
import com.data.woodpecker.vo.Item;
import com.woodpecker.core.aop.RefreshToken;
import com.woodpecker.core.constant.WoodpeckerConstants;
import lombok.Data;
import org.springframework.http.MediaType;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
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
import javax.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.List;

/**
 * 租户控制器。按 workspace 隔离。
 * listOptions 返回下拉项(label=租户名, key=租户ID)。
 */
@RestController
@RequestMapping(value = WoodpeckerConstants.BASE_API_PATH + "/tenant", produces = MediaType.APPLICATION_JSON_VALUE)
@RefreshToken
public class TenantController {

    @Resource
    private TenantService tenantService;

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public Object createTenant(@Valid @RequestBody TenantCreate tenantCreate) {
        return tenantService.create(tenantCreate.getTenant(), tenantCreate.getWorkspaceId());
    }

    @PutMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public Object updateTenant(@Valid @RequestBody TenantUpdate tenantUpdate) {
        return tenantService.update(tenantUpdate.getId(), tenantUpdate.getTenant(), tenantUpdate.getWorkspaceId()) > 0;
    }

    @DeleteMapping(value = "/{id}")
    public Object deleteTenant(@PathVariable Long id) {
        return tenantService.deleteById(id);
    }

    @GetMapping(value = "/list/{workspaceId}")
    public Object listByWorkspaceId(@PathVariable Long workspaceId) {
        return tenantService.listByWorkspaceId(workspaceId);
    }

    @GetMapping(value = "/listOptions/{workspaceId}")
    public Object listOptions(@PathVariable Long workspaceId) {
        List<Tenant> tenantList = tenantService.listByWorkspaceId(workspaceId);
        List<Item> items = new ArrayList<>();
        if (!CollectionUtils.isEmpty(tenantList)) {
            tenantList.forEach(it -> items.add(new Item(it.getTenant(), it.getId() + "")));
        }
        return items;
    }

    @Data
    public static class TenantCreate {
        @NotBlank(message = "租户不能为空")
        private String tenant;
        @NotNull(message = "工作空间ID不能为空")
        private Long workspaceId;
    }

    @Data
    public static class TenantUpdate {
        @NotNull(message = "租户ID不能为空")
        private Long id;
        @NotBlank(message = "租户不能为空")
        private String tenant;
        @NotNull(message = "工作空间ID不能为空")
        private Long workspaceId;
    }
}
