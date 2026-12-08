package com.data.woodpecker.service;

import com.data.woodpecker.entity.Config;
import com.data.woodpecker.mapper.ConfigMapper;
import com.data.woodpecker.utils.ContextHolder;
import com.data.woodpecker.vo.PageResult;
import com.woodpecker.core.enums.Status;
import com.woodpecker.core.exception.WoodpeckerServerException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 配置服务。
 * workspaceId=-1 表示全局配置；默认配置不可删除。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ConfigService {

    private final ConfigMapper configMapper;

    public long create(Long workspaceId, String varKey, String varValue, Boolean isDefault) {
        if (configMapper.selectByVarKey(varKey) != null) {
            throw new WoodpeckerServerException(Status.CONFIG_EXIST_ERROR, varKey);
        }
        Long currentUserId = ContextHolder.getUserId();
        LocalDateTime now = LocalDateTime.now();

        Config config = new Config();
        config.setWorkspaceId(workspaceId);
        config.setVarKey(varKey);
        config.setVarValue(varValue);
        config.setIsDefault(isDefault != null && isDefault);
        config.setCreateBy(currentUserId);
        config.setCreateTime(now);
        config.setUpdateBy(currentUserId);
        config.setUpdateTime(now);
        if (configMapper.insert(config) <= 0) {
            log.info("create config fail : {}", varKey);
            throw new WoodpeckerServerException(Status.CREATE_CONFIG_ERROR, varKey);
        }
        return config.getId();
    }

    public int update(Long id, String varKey, String varValue) {
        Config config = configMapper.selectById(id);
        if (config == null) {
            throw new WoodpeckerServerException(Status.CONFIG_NOT_EXIST_ERROR, varKey);
        }
        config.setVarKey(varKey);
        config.setVarValue(varValue);
        config.setUpdateBy(ContextHolder.getUserId());
        config.setUpdateTime(LocalDateTime.now());
        if (configMapper.updateById(config) <= 0) {
            log.info("update config fail : {}", varKey);
            throw new WoodpeckerServerException(Status.UPDATE_CONFIG_ERROR, varKey);
        }
        return 1;
    }

    public Config getById(long id) {
        return configMapper.selectById(id);
    }

    public PageResult<Config> configPage(Long workspaceId, String searchVal, Integer pageNumber, Integer pageSize) {
        int pn = pageNumber == null || pageNumber < 1 ? 1 : pageNumber;
        int ps = pageSize == null || pageSize <= 0 ? 10 : pageSize;
        String keyword = (searchVal == null || searchVal.trim().isEmpty()) ? null : searchVal.trim();
        long total = configMapper.countConfigPage(workspaceId, keyword);
        List<Config> records = configMapper.configPage(workspaceId, keyword, (pn - 1) * ps, ps);
        return PageResult.of(total, records, pn, ps);
    }

    public int deleteById(long id) {
        Config config = configMapper.selectById(id);
        if (config == null) {
            return 0;
        }
        if (config.getIsDefault() != null && config.getIsDefault()) {
            log.info("can not delete default config : {}", config.getVarKey());
            throw new WoodpeckerServerException(Status.CAN_NOT_DELETE_DEFAULT_CONFIG_ERROR, config.getVarKey());
        }
        return configMapper.deleteById(id);
    }
}
