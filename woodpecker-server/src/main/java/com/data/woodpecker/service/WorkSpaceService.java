package com.data.woodpecker.service;

import com.data.woodpecker.entity.User;
import com.data.woodpecker.entity.UserWorkSpace;
import com.data.woodpecker.entity.WorkSpace;
import com.data.woodpecker.mapper.WorkSpaceMapper;
import com.data.woodpecker.utils.ContextHolder;
import com.data.woodpecker.vo.PageResult;
import com.data.woodpecker.vo.UserVO;
import com.data.woodpecker.vo.WorkSpaceVO;
import com.woodpecker.core.enums.Status;
import com.woodpecker.core.exception.WoodpeckerServerException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 工作空间服务。
 * 创建空间时自动建立创建者的管理员关联(roleId=1)；成员邀请/移除遵循角色鉴权。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WorkSpaceService {

    private final WorkSpaceMapper workSpaceMapper;
    private final UserWorkSpaceService userWorkSpaceService;
    private final UserService userService;

    /** 创建工作空间，并为当前用户建立管理员关联 */
    @Transactional(rollbackFor = Exception.class)
    public long create(String name) {
        if (workSpaceMapper.selectByName(name) != null) {
            throw new WoodpeckerServerException(Status.WORKSPACE_EXIST_ERROR, name);
        }
        Long currentUserId = ContextHolder.getUserId();
        LocalDateTime now = LocalDateTime.now();

        WorkSpace workSpace = new WorkSpace();
        workSpace.setName(name);
        workSpace.setCreateBy(currentUserId);
        workSpace.setCreateTime(now);
        workSpace.setUpdateBy(currentUserId);
        workSpace.setUpdateTime(now);
        if (workSpaceMapper.insert(workSpace) <= 0) {
            log.info("create workspace fail : {}", name);
            throw new WoodpeckerServerException(Status.CREATE_WORKSPACE_ERROR, name);
        }

        UserWorkSpace userWorkSpace = new UserWorkSpace();
        userWorkSpace.setUserId(currentUserId);
        userWorkSpace.setWorkspaceId(workSpace.getId());
        userWorkSpace.setRoleId(1L);
        userWorkSpace.setCreateBy(currentUserId);
        userWorkSpace.setCreateTime(now);
        userWorkSpace.setUpdateBy(currentUserId);
        userWorkSpace.setUpdateTime(now);
        userWorkSpaceService.save(userWorkSpace);

        return workSpace.getId();
    }

    /** 更新工作空间名称 */
    public int update(Long id, String name) {
        WorkSpace workSpace = workSpaceMapper.selectById(id);
        if (workSpace == null) {
            throw new WoodpeckerServerException(Status.WORKSPACE_NOT_EXIST_ERROR, name);
        }
        workSpace.setName(name);
        workSpace.setUpdateBy(ContextHolder.getUserId());
        workSpace.setUpdateTime(LocalDateTime.now());
        if (workSpaceMapper.updateById(workSpace) <= 0) {
            log.info("update workspace fail : {}", name);
            throw new WoodpeckerServerException(Status.UPDATE_WORKSPACE_ERROR, name);
        }
        return 1;
    }

    public WorkSpace getById(long id) {
        return workSpaceMapper.selectById(id);
    }

    public int deleteById(long id) {
        return workSpaceMapper.deleteById(id);
    }

    /** 当前用户所属的工作空间列表 */
    public List<WorkSpaceVO> listByUserId() {
        return userWorkSpaceService.listWorkSpaceByUserId(ContextHolder.getUserId());
    }

    /** 工作空间成员分页 */
    public PageResult<UserVO> listUserByWorkspaceId(Long workspaceId, Integer pageNumber, Integer pageSize) {
        return userWorkSpaceService.getWorkSpaceUserPage(workspaceId,
                pageNumber == null ? 1 : pageNumber, pageSize == null ? 10 : pageSize);
    }

    /** 邀请用户加入工作空间（按登录名匹配，email 若提供则校验） */
    public long inviteUserIntoWorkspace(String username, String email, Long workspaceId) {
        User user = userService.getByUsername(username);
        if (user == null || (StringUtils.hasText(email) && !email.equals(user.getEmail()))) {
            throw new WoodpeckerServerException(Status.USER_IS_NOT_EXIST_ERROR);
        }

        UserWorkSpace exist = userWorkSpaceService.selectByUserIdAndWorkspaceId(user.getId(), workspaceId);
        if (exist != null) {
            throw new WoodpeckerServerException(Status.USER_IS_IN_WORKSPACE_ERROR);
        }

        Long currentUserId = ContextHolder.getUserId();
        LocalDateTime now = LocalDateTime.now();
        UserWorkSpace userWorkSpace = new UserWorkSpace();
        userWorkSpace.setUserId(user.getId());
        userWorkSpace.setWorkspaceId(workspaceId);
        userWorkSpace.setRoleId(0L);
        userWorkSpace.setCreateBy(currentUserId);
        userWorkSpace.setCreateTime(now);
        userWorkSpace.setUpdateBy(currentUserId);
        userWorkSpace.setUpdateTime(now);
        userWorkSpaceService.save(userWorkSpace);

        return userWorkSpace.getId();
    }

    /** 将用户移出工作空间：仅管理员(roleId=1)或本人可操作，且不能移出用户唯一的空间 */
    public boolean removeUser(Long userId, Long workspaceId) {
        List<UserWorkSpace> userWorkSpaceList = userWorkSpaceService.listByUserId(userId);
        if (!CollectionUtils.isEmpty(userWorkSpaceList) && userWorkSpaceList.size() == 1) {
            throw new WoodpeckerServerException(Status.USER_HAS_ONLY_ONE_WORKSPACE);
        }

        Long currentUserId = ContextHolder.getUserId();
        UserWorkSpace current = userWorkSpaceService.selectByUserIdAndWorkspaceId(currentUserId, workspaceId);
        if (current != null
                && ((current.getRoleId() != null && current.getRoleId() == 1L) || userId.equals(currentUserId))) {
            return userWorkSpaceService.removeByUserIdAndWorkspaceId(userId, workspaceId);
        }

        throw new WoodpeckerServerException(Status.USER_HAS_NO_AUTHORIZE_TO_REMOVE);
    }
}
