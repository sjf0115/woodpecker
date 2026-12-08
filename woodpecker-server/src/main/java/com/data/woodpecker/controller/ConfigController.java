package com.data.woodpecker.controller;

import com.data.woodpecker.service.ConfigService;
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
 * 配置控制器。按 workspace 隔离(workspaceId=-1 为全局)。
 * 分页支持可选 searchVal 模糊搜索 var_key。
 */
@RestController
@RequestMapping(value = WoodpeckerConstants.BASE_API_PATH + "/config", produces = MediaType.APPLICATION_JSON_VALUE)
@RefreshToken
public class ConfigController {

    @Resource
    private ConfigService configService;

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public Object createConfig(@Valid @RequestBody ConfigCreate configCreate) {
        return configService.create(configCreate.getWorkspaceId(), configCreate.getVarKey(),
                configCreate.getVarValue(), configCreate.getIsDefault());
    }

    @PutMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public Object updateConfig(@Valid @RequestBody ConfigUpdate configUpdate) {
        return configService.update(configUpdate.getId(), configUpdate.getVarKey(), configUpdate.getVarValue()) > 0;
    }

    @DeleteMapping(value = "/{id}")
    public Object deleteConfig(@PathVariable Long id) {
        return configService.deleteById(id);
    }

    @GetMapping(value = "/page")
    public Object page(@RequestParam("workspaceId") Long workspaceId,
                       @RequestParam(value = "searchVal", required = false) String searchVal,
                       @RequestParam("pageNumber") Integer pageNumber,
                       @RequestParam("pageSize") Integer pageSize) {
        return configService.configPage(workspaceId, searchVal, pageNumber, pageSize);
    }

    @Data
    public static class ConfigCreate {
        @NotNull(message = "工作空间ID不能为空")
        private Long workspaceId;
        @NotBlank(message = "配置键不能为空")
        private String varKey;
        private String varValue;
        private Boolean isDefault;
    }

    @Data
    public static class ConfigUpdate {
        @NotNull(message = "配置ID不能为空")
        private Long id;
        @NotBlank(message = "配置键不能为空")
        private String varKey;
        private String varValue;
    }
}
