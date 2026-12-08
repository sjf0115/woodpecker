package com.data.woodpecker.service;

import com.data.woodpecker.entity.User;
import com.data.woodpecker.entity.UserWorkSpace;
import com.data.woodpecker.entity.WorkSpace;
import com.data.woodpecker.mapper.UserMapper;
import com.data.woodpecker.mapper.WorkSpaceMapper;
import com.data.woodpecker.vo.UserLoginResult;
import com.woodpecker.core.enums.Status;
import com.woodpecker.core.exception.WoodpeckerServerException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.mindrot.jbcrypt.BCrypt;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户服务。密码由 MD5 改为 BCrypt(jbcrypt)，
 * 去 MyBatis-Plus（改用注解式 Mapper + 具体 Service）。
 * 注册时自动创建默认工作空间并建立管理员关联(roleId=1)。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserMapper userMapper;
    private final WorkSpaceMapper workSpaceMapper;
    private final UserWorkSpaceService userWorkSpaceService;

    /** 按登录名查询用户 */
    public User getByUsername(String userId) {
        return userMapper.findByUserId(userId);
    }

    public User getById(Long id) {
        return userMapper.findById(id);
    }

    /** 登录：BCrypt 校验密码，成功返回不含密码的 UserLoginResult */
    public UserLoginResult login(String userId, String password) {
        User user = userMapper.findByUserId(userId);
        if (user != null && user.getPassword() != null && BCrypt.checkpw(password, user.getPassword())) {
            UserLoginResult result = new UserLoginResult();
            BeanUtils.copyProperties(user, result);
            return result;
        }
        log.error("Username({}) password is wrong", userId);
        throw new WoodpeckerServerException(Status.USERNAME_OR_PASSWORD_ERROR);
    }

    /** 注册：BCrypt 加密 + 创建默认工作空间 + 管理员关联 */
    @Transactional(rollbackFor = Exception.class)
    public UserLoginResult register(User registerUser) {
        String userId = registerUser.getUserId();
        if (userMapper.countByUserId(userId) > 0) {
            log.info("The username({}) has been registered", userId);
            throw new WoodpeckerServerException(Status.USERNAME_HAS_BEEN_REGISTERED_ERROR, userId);
        }

        User user = new User();
        user.setStatus(1);
        user.setUserId(userId);
        user.setUserName(registerUser.getUserName() == null ? userId : registerUser.getUserName());
        user.setPassword(BCrypt.hashpw(registerUser.getPassword(), BCrypt.gensalt()));
        user.setEmail(registerUser.getEmail());
        user.setPhone(registerUser.getPhone());
        user.setAdmin(false);
        user.setCreator(userId);
        user.setModifier(userId);

        if (userMapper.insert(user) <= 0) {
            log.info("Register fail, userId:{}", userId);
            throw new WoodpeckerServerException(Status.REGISTER_USER_ERROR, userId);
        }

        LocalDateTime now = LocalDateTime.now();
        WorkSpace workSpace = new WorkSpace();
        workSpace.setName(userId + "'s default");
        workSpace.setCreateBy(user.getId());
        workSpace.setCreateTime(now);
        workSpace.setUpdateBy(user.getId());
        workSpace.setUpdateTime(now);
        workSpaceMapper.insert(workSpace);

        UserWorkSpace userWorkSpace = new UserWorkSpace();
        userWorkSpace.setUserId(user.getId());
        userWorkSpace.setWorkspaceId(workSpace.getId());
        userWorkSpace.setRoleId(1L);
        userWorkSpace.setCreateBy(user.getId());
        userWorkSpace.setCreateTime(now);
        userWorkSpace.setUpdateBy(user.getId());
        userWorkSpace.setUpdateTime(now);
        userWorkSpaceService.save(userWorkSpace);

        UserLoginResult result = new UserLoginResult();
        BeanUtils.copyProperties(user, result);
        return result;
    }

    /** 重置密码：校验旧密码 + 两次新密码一致 */
    public boolean resetPassword(Long id, String oldPassword, String newPassword, String newPasswordConfirm) {
        User user = userMapper.findById(id);
        if (user == null) {
            log.info("User({}) not exist", id);
            throw new WoodpeckerServerException(Status.USER_IS_NOT_EXIST_ERROR);
        }
        if (!BCrypt.checkpw(oldPassword, user.getPassword())) {
            throw new WoodpeckerServerException(Status.OLD_PASSWORD_IS_INCORRECT_ERROR);
        }
        if (!newPassword.equals(newPasswordConfirm)) {
            throw new WoodpeckerServerException(Status.NEW_PASSWORD_CONFIRM_IS_INCORRECT_ERROR);
        }
        String hashed = BCrypt.hashpw(newPassword, BCrypt.gensalt());
        return userMapper.updatePassword(id, hashed, user.getUserId()) > 0;
    }

    public List<User> getAllUsers() {
        return userMapper.findAll();
    }

    /** 管理员创建用户（BCrypt 加密） */
    public boolean createUser(User user, String operator) {
        if (userMapper.countByUserId(user.getUserId()) > 0) {
            log.warn("用户ID已存在: {}", user.getUserId());
            return false;
        }
        user.setStatus(1);
        user.setPassword(BCrypt.hashpw(user.getPassword(), BCrypt.gensalt()));
        if (user.getAdmin() == null) {
            user.setAdmin(false);
        }
        if (user.getUserName() == null) {
            user.setUserName(user.getUserId());
        }
        user.setCreator(operator);
        user.setModifier(operator);
        return userMapper.insert(user) > 0;
    }

    /** 禁用用户 */
    public boolean disableUser(String userId, String operator) {
        return userMapper.disableUser(userId, operator) > 0;
    }
}
