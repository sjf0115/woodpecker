package com.data.woodpecker.service;

import com.data.woodpecker.entity.UserWorkSpace;
import com.data.woodpecker.mapper.UserWorkSpaceMapper;
import com.data.woodpecker.vo.PageResult;
import com.data.woodpecker.vo.UserVO;
import com.data.woodpecker.vo.WorkSpaceVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 用户-工作空间关联服务。
 * 承载两条 JOIN 查询：用户所属空间列表、空间成员分页。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserWorkSpaceService {

    private final UserWorkSpaceMapper userWorkSpaceMapper;

    public boolean save(UserWorkSpace userWorkSpace) {
        return userWorkSpaceMapper.insert(userWorkSpace) > 0;
    }

    public List<WorkSpaceVO> listWorkSpaceByUserId(Long userId) {
        return userWorkSpaceMapper.listWorkSpaceByUserId(userId);
    }

    public PageResult<UserVO> getWorkSpaceUserPage(Long workspaceId, int pageNumber, int pageSize) {
        int pn = Math.max(pageNumber, 1);
        int ps = pageSize <= 0 ? 10 : pageSize;
        long total = userWorkSpaceMapper.countUserByWorkspaceId(workspaceId);
        List<UserVO> records = userWorkSpaceMapper.listUserByWorkspaceId(workspaceId, (pn - 1) * ps, ps);
        return PageResult.of(total, records, pn, ps);
    }

    public UserWorkSpace selectByUserIdAndWorkspaceId(Long userId, Long workspaceId) {
        return userWorkSpaceMapper.selectByUserIdAndWorkspaceId(userId, workspaceId);
    }

    public List<UserWorkSpace> listByUserId(Long userId) {
        return userWorkSpaceMapper.listByUserId(userId);
    }

    public int countByUserId(Long userId) {
        return userWorkSpaceMapper.countByUserId(userId);
    }

    public boolean removeByUserIdAndWorkspaceId(Long userId, Long workspaceId) {
        return userWorkSpaceMapper.deleteByUserIdAndWorkspaceId(userId, workspaceId) > 0;
    }
}
