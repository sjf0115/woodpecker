package com.data.woodpecker.service;

import com.data.woodpecker.entity.AccessToken;
import com.data.woodpecker.mapper.AccessTokenMapper;
import com.data.woodpecker.utils.ContextHolder;
import com.data.woodpecker.vo.PageResult;
import com.woodpecker.core.constant.WoodpeckerConstants;
import com.woodpecker.core.exception.WoodpeckerServerException;
import com.woodpecker.core.utils.TokenManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * 访问令牌服务。
 * 基于当前登录 token 派生长期令牌，过期时间以秒为单位传入 TokenManager。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AccessTokenService {

    private static final DateTimeFormatter DATE_TIME_FORMATTER =
            DateTimeFormatter.ofPattern(WoodpeckerConstants.YYYY_MM_DD_HH_MM_SS);

    private final AccessTokenMapper accessTokenMapper;
    private final TokenManager tokenManager;

    /** 校验长期令牌是否存在（供 @CheckTokenExist 使用） */
    public boolean checkTokenExist(String token) {
        if (token == null) {
            return false;
        }
        token = token.replace("Bearer ", "");
        return accessTokenMapper.selectByToken(token) != null;
    }

    public AccessToken getById(Long id) {
        return accessTokenMapper.selectById(id);
    }

    /** 创建长期令牌 */
    public Long create(Long workspaceId, String expireTime) {
        LocalDateTime expireDateTime = LocalDateTime.parse(expireTime, DATE_TIME_FORMATTER);
        LocalDateTime now = LocalDateTime.now();
        if (expireDateTime.isBefore(now)) {
            throw new WoodpeckerServerException("expire time must after now");
        }
        long secondsBetween = ChronoUnit.SECONDS.between(now, expireDateTime);
        String token = tokenManager.generateToken(
                String.valueOf(ContextHolder.getParam(WoodpeckerConstants.TOKEN)), secondsBetween);

        Long currentUserId = ContextHolder.getUserId();
        AccessToken accessToken = new AccessToken();
        accessToken.setToken(token);
        accessToken.setUserId(currentUserId);
        accessToken.setWorkspaceId(workspaceId);
        accessToken.setExpireTime(expireDateTime);
        accessToken.setCreateBy(currentUserId);
        accessToken.setCreateTime(now);
        accessToken.setUpdateBy(currentUserId);
        accessToken.setUpdateTime(now);
        accessTokenMapper.insert(accessToken);

        return accessToken.getId();
    }

    /** 更新令牌过期时间（变化时重新派生 token） */
    public Long update(Long id, Long workspaceId, String expireTime) {
        AccessToken accessToken = accessTokenMapper.selectById(id);
        if (accessToken == null) {
            throw new WoodpeckerServerException("token not exist");
        }
        LocalDateTime expireDateTime = LocalDateTime.parse(expireTime, DATE_TIME_FORMATTER);
        LocalDateTime now = LocalDateTime.now();
        if (expireDateTime.isBefore(now)) {
            throw new WoodpeckerServerException("expire time must after now");
        }
        if (!expireDateTime.isEqual(accessToken.getExpireTime())) {
            long secondsBetween = ChronoUnit.SECONDS.between(now, expireDateTime);
            String token = tokenManager.generateToken(
                    String.valueOf(ContextHolder.getParam(WoodpeckerConstants.TOKEN)), secondsBetween);
            accessToken.setToken(token);
            accessToken.setWorkspaceId(workspaceId);
            accessToken.setExpireTime(expireDateTime);
            accessToken.setUpdateBy(ContextHolder.getUserId());
            accessToken.setUpdateTime(now);
            accessTokenMapper.updateById(accessToken);
        }
        return accessToken.getId();
    }

    public boolean deleteToken(Long id) {
        return accessTokenMapper.deleteById(id) > 0;
    }

    /** 令牌分页（按 workspace + 当前用户） */
    public PageResult<AccessToken> page(Long workspaceId, Long userId, Integer pageNumber, Integer pageSize) {
        int pn = pageNumber == null || pageNumber < 1 ? 1 : pageNumber;
        int ps = pageSize == null || pageSize <= 0 ? 10 : pageSize;
        long total = accessTokenMapper.countPage(workspaceId, userId);
        List<AccessToken> records = accessTokenMapper.page(workspaceId, userId, (pn - 1) * ps, ps);
        return PageResult.of(total, records, pn, ps);
    }
}
