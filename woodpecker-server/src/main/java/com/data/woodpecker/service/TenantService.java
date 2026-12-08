package com.data.woodpecker.service;

import com.data.woodpecker.entity.Tenant;
import com.data.woodpecker.mapper.TenantMapper;
import com.data.woodpecker.utils.ContextHolder;
import com.woodpecker.core.enums.Status;
import com.woodpecker.core.exception.WoodpeckerServerException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 租户服务。按 workspace 隔离。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TenantService {

    private final TenantMapper tenantMapper;

    public long create(String tenant, Long workspaceId) {
        if (tenantMapper.selectByTenant(tenant) != null) {
            throw new WoodpeckerServerException(Status.TENANT_EXIST_ERROR, tenant);
        }
        Long currentUserId = ContextHolder.getUserId();
        LocalDateTime now = LocalDateTime.now();

        Tenant entity = new Tenant();
        entity.setTenant(tenant);
        entity.setWorkspaceId(workspaceId);
        entity.setCreateBy(currentUserId);
        entity.setCreateTime(now);
        entity.setUpdateBy(currentUserId);
        entity.setUpdateTime(now);
        if (tenantMapper.insert(entity) <= 0) {
            log.info("create tenant fail : {}", tenant);
            throw new WoodpeckerServerException(Status.CREATE_TENANT_ERROR, tenant);
        }
        return entity.getId();
    }

    public int update(Long id, String tenant, Long workspaceId) {
        Tenant entity = tenantMapper.selectById(id);
        if (entity == null) {
            throw new WoodpeckerServerException(Status.TENANT_NOT_EXIST_ERROR, tenant);
        }
        entity.setTenant(tenant);
        entity.setWorkspaceId(workspaceId);
        entity.setUpdateBy(ContextHolder.getUserId());
        entity.setUpdateTime(LocalDateTime.now());
        if (tenantMapper.updateById(entity) <= 0) {
            log.info("update tenant fail : {}", tenant);
            throw new WoodpeckerServerException(Status.UPDATE_TENANT_ERROR, tenant);
        }
        return 1;
    }

    public Tenant getById(long id) {
        return tenantMapper.selectById(id);
    }

    public List<Tenant> listByWorkspaceId(long workspaceId) {
        return tenantMapper.listByWorkspaceId(workspaceId);
    }

    public int deleteById(long id) {
        return tenantMapper.deleteById(id);
    }
}
